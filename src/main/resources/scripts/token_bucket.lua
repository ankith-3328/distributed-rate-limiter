-- KEYS[1] = bucket key
-- ARGV[1] = capacity
-- ARGV[2] = refill_tokens (tokens added per refill period)
-- ARGV[3] = refill_period_seconds
-- ARGV[4] = now (unix seconds, passed from app to keep this script deterministic)

local key = KEYS[1]
local capacity = tonumber(ARGV[1])
local refill_tokens = tonumber(ARGV[2])
local refill_period = tonumber(ARGV[3])
local now = tonumber(ARGV[4])

local bucket = redis.call("HMGET", key, "tokens", "last_refill")
local tokens = tonumber(bucket[1])
local last_refill = tonumber(bucket[2])

if tokens == nil then
    tokens = capacity
    last_refill = now
end

-- how many refill periods have elapsed since last check
local elapsed = now - last_refill
if elapsed > 0 then
    local periods = math.floor(elapsed / refill_period)
    if periods > 0 then
        tokens = math.min(capacity, tokens + (periods * refill_tokens))
        last_refill = last_refill + (periods * refill_period)
    end
end

local allowed = 0
if tokens > 0 then
    tokens = tokens - 1
    allowed = 1
end

redis.call("HMSET", key, "tokens", tokens, "last_refill", last_refill)
redis.call("EXPIRE", key, refill_period * 100)  -- safety TTL so idle buckets don't live forever

return allowed