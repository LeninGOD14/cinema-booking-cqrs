package dev.jpap.cinema_booking_cqrs.application.projection;

import org.springframework.stereotype.Component;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Component
public class ReadModelUpdateLock {

	private final ReadWriteLock readWriteLock = new ReentrantReadWriteLock(true);

	public void runProjection(Runnable projection) {
		Lock sharedLock = readWriteLock.readLock();
		sharedLock.lock();
		try {
			projection.run();
		} finally {
			sharedLock.unlock();
		}
	}

	public void runRebuild(Runnable rebuild) {
		Lock exclusiveLock = readWriteLock.writeLock();
		exclusiveLock.lock();
		try {
			rebuild.run();
		} finally {
			exclusiveLock.unlock();
		}
	}

}
