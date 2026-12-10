-- Lua 脚本：恢复库存
-- KEYS[1]: 库存key (例如: stock:fare:1)
-- ARGV[1]: 恢复数量

local stock_key = KEYS[1]
local quantity = tonumber(ARGV[1])

-- 1. 检查 Key 是否存在
if redis.call('exists', stock_key) == 0 then
    return -1 -- Key 不存在
end

-- 2. 增加库存
redis.call('incrby', stock_key, quantity)
return 1 -- 恢复成功
