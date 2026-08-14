math.randomseed(os.time())
request = function()
    local user_id = "user-" .. math.random(1, 1000)
    return wrk.format("GET", "/api/test", {["X-User-Id"] = user_id})
end
