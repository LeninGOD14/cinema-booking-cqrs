package dev.jpap.cinema_booking_cqrs.integration;

import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommand;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.RateMovieCommand;
import dev.jpap.cinema_booking_cqrs.application.command.RateMovieCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.projection.ProjectionDispatcher;
import dev.jpap.cinema_booking_cqrs.application.projection.SynchronizationMode;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerRatingView;
import dev.jpap.cinema_booking_cqrs.application.query.MovieRatingQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.MovieRatingView;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.TopRatedMoviesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.TopRatedMovieView;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.event.MovieRated;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.rating.MovieRatingId;
import dev.jpap.cinema_booking_cqrs.domain.rating.StarRating;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.ondemand.ReadModelRebuilder;
import dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.scheduled.TopRatedMoviesScheduledJob;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class MovieRatingIntegrationTest {

	private static final long MOVIE_ID = 4;
	private static final long OTHER_MOVIE_ID = 1;
	private static final long CINEMA_COMPLEX_ID = 3;
	private static final long AUDITORIUM_ID = 8;
	private static final long CUSTOMER_ID = 1;
	private static final ZoneId TIME_ZONE = ZoneId.of("America/Guayaquil");

	@Autowired
	private MockMvcTester mockMvcTester;
	@Autowired
	private JdbcClient jdbcClient;
	@Autowired
	private StringRedisTemplate stringRedisTemplate;
	@Autowired
	private ProjectionDispatcher projectionDispatcher;
	@Autowired
	private ReadModelRebuilder readModelRebuilder;
	@Autowired
	private TopRatedMoviesScheduledJob topRatedMoviesScheduledJob;
	@Autowired
	private PurchaseTicketsCommandHandler purchaseTicketsCommandHandler;
	@Autowired
	private RateMovieCommandHandler rateMovieCommandHandler;
	@Autowired
	private MovieRatingQueryPort movieRatingQueryPort;
	@Autowired
	private TopRatedMoviesQueryPort topRatedMoviesQueryPort;
	@Autowired
	private ShowtimesQueryPort showtimesQueryPort;
	private Instant startsAt;
	private ScreeningId screeningId;

	@BeforeEach
	void insertScreeningOfUnratedMovies() {
		jdbcClient.sql("delete from movie_rating").update();
		startsAt = Instant.now().plus(Duration.ofDays(70)).truncatedTo(ChronoUnit.MILLIS);
		screeningId = TestScreenings.insertScreening(jdbcClient, MOVIE_ID, AUDITORIUM_ID, startsAt);
		readModelRebuilder.rebuild();
	}

	@Test
	void shouldStoreRatingAndReflectItInEveryViewWithinTheSameRequest() {
		watchMovie(CUSTOMER_ID, "A1");

		assertThat(postRating(CUSTOMER_ID, 4)).hasStatus(HttpStatus.CREATED)
				.bodyJson().extractingPath("$.movieRatingId").isNotNull();

		assertThat(countStoredRatings()).isEqualTo(1);
		assertThat(mockMvcTester.get().uri("/api/movies/{id}/rating", MOVIE_ID)).hasStatus(HttpStatus.OK)
				.bodyJson().extractingPath("$.averageStars").isEqualTo(4.0);
		assertThat(mockMvcTester.get().uri("/api/top-rated-movies")).hasStatus(HttpStatus.OK)
				.bodyJson().extractingPath("$[0].movieId").isEqualTo((int) MOVIE_ID);
		assertThat(showtimesQueryPort.findShowtimes(CINEMA_COMPLEX_ID, screeningDate()).movies())
				.filteredOn(movie -> movie.movieId() == MOVIE_ID)
				.singleElement()
				.satisfies(movie -> {
					assertThat(movie.averageStars()).isEqualByComparingTo("4.00");
					assertThat(movie.ratingCount()).isEqualTo(1);
				});
	}

	@Test
	void shouldRespondWithViolatedRuleWhenRatingIsNotAllowed() {
		assertThat(postRating(CUSTOMER_ID, 5)).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT)
				.bodyJson().extractingPath("$.rule").isEqualTo("ConfirmedPurchaseRequired");

		purchaseSeat(CUSTOMER_ID, "A1");
		assertThat(postRating(CUSTOMER_ID, 5)).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT)
				.bodyJson().extractingPath("$.rule").isEqualTo("ScreeningNotStarted");
		assertThat(postRating(CUSTOMER_ID, 6)).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT)
				.bodyJson().extractingPath("$.rule").isEqualTo("InvalidStarRating");

		assertThat(countStoredRatings()).isZero();
		assertThat(findMovieRating().ratingCount()).isZero();
	}

	@Test
	void shouldReplacePreviousRatingOfTheSameCustomer() {
		watchMovie(CUSTOMER_ID, "A1");

		MovieRatingId originalId = rate(CUSTOMER_ID, 1);
		MovieRatingId replacedId = rate(CUSTOMER_ID, 5);

		assertThat(replacedId).isEqualTo(originalId);
		assertThat(countStoredRatings()).isEqualTo(1);
		assertThat(findMovieRating().averageStars()).isEqualByComparingTo("5.00");
		assertThat(findMovieRating().ratingCount()).isEqualTo(1);
	}

	@Test
	void shouldLeaveTheSameReadModelWhenEventIsProjectedTwice() {
		MovieRated movieRated = movieRated(CUSTOMER_ID, 4, Instant.now());
		projectionDispatcher.dispatch(movieRated(2, 1, Instant.now()), SynchronizationMode.EVENTUAL);
		projectionDispatcher.dispatch(movieRated, SynchronizationMode.EVENTUAL);
		List<Object> viewsAfterFirstDelivery = readViews();

		projectionDispatcher.dispatch(movieRated, SynchronizationMode.EVENTUAL);

		assertThat(readViews()).isEqualTo(viewsAfterFirstDelivery);
		assertThat(findMovieRating().averageStars()).isEqualByComparingTo("2.50");
		assertThat(findMovieRating().ratingCount()).isEqualTo(2);
	}

	@Test
	void shouldIgnoreOutdatedEventDeliveredAfterANewerOne() {
		Instant firstRatingTime = Instant.now();
		MovieRated outdatedEvent = movieRated(CUSTOMER_ID, 1, firstRatingTime);
		projectionDispatcher.dispatch(outdatedEvent, SynchronizationMode.EVENTUAL);
		projectionDispatcher.dispatch(
				movieRated(CUSTOMER_ID, 5, firstRatingTime.plus(1, ChronoUnit.MICROS)), SynchronizationMode.EVENTUAL);

		projectionDispatcher.dispatch(outdatedEvent, SynchronizationMode.EVENTUAL);

		assertThat(findMovieRating().ratings()).extracting(CustomerRatingView::stars).containsExactly(5);
	}

	@Test
	void shouldSummarizeEveryRatingWhenEventsAreProjectedConcurrently() {
		try (ExecutorService executorService = Executors.newFixedThreadPool(8)) {
			IntStream.rangeClosed(1, 40).forEach(customerId -> executorService.submit(() ->
					projectionDispatcher.dispatch(
							movieRated(customerId, customerId % 2 == 0 ? 5 : 2, Instant.now()),
							SynchronizationMode.IMMEDIATE)));
		}

		assertThat(findMovieRating().ratingCount()).isEqualTo(40);
		assertThat(findMovieRating().averageStars()).isEqualByComparingTo("3.50");
	}

	@Test
	void shouldKeepOneRatingWhenTheSameCustomerRatesConcurrently() {
		watchMovie(CUSTOMER_ID, "A1");

		try (ExecutorService executorService = Executors.newFixedThreadPool(6)) {
			assertThat(IntStream.range(0, 6)
					.mapToObj(attemptNumber -> executorService.submit(() -> {
						try {
							rate(CUSTOMER_ID, 3);
							return true;
						} catch (OptimisticLockingFailureException exception) {
							return false;
						}
					}))
					.toList())
					.extracting(Future::get)
					.contains(true);
		}

		assertThat(countStoredRatings()).isEqualTo(1);
		assertThat(findMovieRating().ratingCount()).isEqualTo(1);
	}

	@Test
	void shouldCorrectAlteredRankingWhenScheduledJobRuns() {
		watchMovie(CUSTOMER_ID, "A1");
		rate(CUSTOMER_ID, 4);
		List<TopRatedMovieView> expectedRanking = topRatedMoviesQueryPort.findTopRatedMovies();
		stringRedisTemplate.opsForZSet().add(
				"cinema:top-rated-movies:ranking", Long.toString(OTHER_MOVIE_ID), 9.99);
		assertThat(topRatedMoviesQueryPort.findTopRatedMovies()).isNotEqualTo(expectedRanking);

		topRatedMoviesScheduledJob.updateRanking();

		assertThat(topRatedMoviesQueryPort.findTopRatedMovies()).isEqualTo(expectedRanking);
	}

	@Test
	void shouldRestoreTheSameRatingViewsWhenReadModelsAreRebuilt() {
		watchMovie(CUSTOMER_ID, "A1");
		watchMovie(2, "A2");
		watchMovie(3, "A3");
		rate(CUSTOMER_ID, 5);
		rate(2, 4);
		rate(3, 4);
		List<Object> projectedViews = readViews();
		stringRedisTemplate.delete(List.of(
				"cinema:movie-rating:%d:customer-ratings".formatted(MOVIE_ID),
				"cinema:movie-rating:%d:summary".formatted(MOVIE_ID),
				"cinema:top-rated-movies:ranking",
				"cinema:top-rated-movies:rating-counts"));
		assertThat(findConsistency()).bodyJson().extractingPath("$.consistent").isEqualTo(false);
		assertThat(findConsistency()).bodyJson().extractingPath("$.differingCustomerIds").asArray()
				.containsExactly(1, 2, 3);

		readModelRebuilder.rebuild();

		assertThat(readViews()).isEqualTo(projectedViews);
		assertThat(findMovieRating().averageStars()).isEqualByComparingTo("4.33");
		assertThat(findConsistency()).bodyJson().extractingPath("$.consistent").isEqualTo(true);
	}

	@Test
	void shouldRespondNotFoundForUnknownMovie() {
		assertThat(mockMvcTester.get().uri("/api/movies/999/rating")).hasStatus(HttpStatus.NOT_FOUND);
	}

	private void watchMovie(long customerId, String seatCode) {
		jdbcClient.sql("update screening set starts_at = :startsAt where id = :screeningId")
				.param("startsAt", startsAt.atZone(TIME_ZONE).toOffsetDateTime())
				.param("screeningId", screeningId.value())
				.update();
		purchaseSeat(customerId, seatCode);
		TestScreenings.startScreening(jdbcClient, screeningId);
	}

	private void purchaseSeat(long customerId, String seatCode) {
		purchaseTicketsCommandHandler.purchaseTickets(new PurchaseTicketsCommand(
				screeningId, new CustomerId(customerId), List.of(SeatCode.parse(seatCode))));
	}

	private MovieRatingId rate(long customerId, int stars) {
		return rateMovieCommandHandler.rateMovie(
				new RateMovieCommand(screeningId, new CustomerId(customerId), new StarRating(stars)));
	}

	private MvcTestResult postRating(long customerId, int stars) {
		return mockMvcTester.post().uri("/api/movie-ratings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"screeningId\":%d,\"customerId\":%d,\"stars\":%d}"
						.formatted(screeningId.value(), customerId, stars))
				.exchange();
	}

	private MovieRated movieRated(long customerId, int stars, Instant occurredAt) {
		return new MovieRated(
				UUID.randomUUID(), occurredAt.truncatedTo(ChronoUnit.MICROS), MovieRatingId.generate(),
				new MovieId(MOVIE_ID), new CustomerId(customerId), screeningId, new StarRating(stars));
	}

	private MvcTestResult findConsistency() {
		return mockMvcTester.get()
				.uri("/api/administration/diagnostics/movies/{id}/rating-consistency", MOVIE_ID)
				.exchange();
	}

	private long countStoredRatings() {
		return jdbcClient.sql("select count(*) from movie_rating").query(Long.class).single();
	}

	private MovieRatingView findMovieRating() {
		return movieRatingQueryPort.findMovieRating(MOVIE_ID).orElseThrow();
	}

	private List<Object> readViews() {
		return List.of(findMovieRating(), topRatedMoviesQueryPort.findTopRatedMovies());
	}

	private LocalDate screeningDate() {
		return LocalDate.ofInstant(startsAt, TIME_ZONE);
	}
}
