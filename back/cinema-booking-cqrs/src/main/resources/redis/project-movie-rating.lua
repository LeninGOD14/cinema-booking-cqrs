local customerRatingsKey, summaryKey, rankingKey, rankingCountsKey = KEYS[1], KEYS[2], KEYS[3], KEYS[4]
local movieId, customerId, ratedAtInMicroseconds, customerRatingJson = ARGV[1], ARGV[2], ARGV[3], ARGV[4]

local storedRatingJson = redis.call('HGET', customerRatingsKey, customerId)
if storedRatingJson and cjson.decode(storedRatingJson).ratedAtInMicroseconds > tonumber(ratedAtInMicroseconds) then
  return 0
end
redis.call('HSET', customerRatingsKey, customerId, customerRatingJson)

local ratingCount, totalStars = 0, 0
for _, ratingJson in ipairs(redis.call('HVALS', customerRatingsKey)) do
  ratingCount = ratingCount + 1
  totalStars = totalStars + cjson.decode(ratingJson).stars
end
local averageInHundredths = math.floor((200 * totalStars + ratingCount) / (2 * ratingCount))
local averageStars = string.format('%.2f', averageInHundredths / 100)

redis.call('HSET', summaryKey, 'averageStars', averageStars, 'ratingCount', ratingCount)
redis.call('ZADD', rankingKey, averageStars, movieId)
redis.call('HSET', rankingCountsKey, movieId, ratingCount)
return 1
