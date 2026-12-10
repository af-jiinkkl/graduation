-- Lua 脚本：扣减库存
-- KEYS[1]: 库存key (例如: stock:fare:1)
-- ARGV[1]: 扣减数量

local stock_key = KEYS[1]
local quantity = tonumber(ARGV[1])

-- 1. 检查 Key 是否存在
if redis.call('exists', stock_key) == 0 then
    return -1 -- Key 不存在，需要从数据库预热
end

-- 2. 获取当前库存
local current_stock = tonumber(redis.call('get', stock_key))

-- 3. 检查库存是否充足
if current_stock < quantity then
    return 0 -- 库存不足
end

-- 4. 扣减库存
redis.call('decrby', stock_key, quantity)
return 1 -- 扣减成功
