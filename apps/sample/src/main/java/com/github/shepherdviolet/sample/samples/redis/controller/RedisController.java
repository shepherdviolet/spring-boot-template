package com.github.shepherdviolet.sample.samples.redis.controller;

import com.github.shepherdviolet.glacimon.java.misc.DateTimeUtils;
import com.github.shepherdviolet.sample.samples.redis.lettuce.RedisCommands;
import io.lettuce.core.ScriptOutputType;
import io.lettuce.core.ScoredValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Redis使用示例(Lettuce)
 *
 * @author S.Violet
 */
@RestController
@RequestMapping("/redis")
public class RedisController {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private RedisCommands redisCommands;

    /**
     * String: 读取旧值并写入当前时间
     * http://localhost:8000/redis/lettuce
     */
    @RequestMapping("/lettuce")
    public String lettuce() {
        String ret = redisCommands.stringCommands().get("sample-lettuce-1");
        redisCommands.stringCommands().set("sample-lettuce-1", DateTimeUtils.currentDateTimeString());
        return ret;
    }

    /**
     * String: 设置并读取
     * http://localhost:8000/redis/string?key=sample-string-1&value=hello
     */
    @RequestMapping("/string")
    public String string(@RequestParam(defaultValue = "sample-string-1") String key,
                         @RequestParam(defaultValue = "hello") String value) {
        redisCommands.stringCommands().set(key, value);
        return redisCommands.stringCommands().get(key);
    }

    /**
     * Hash: 写入并读取全部字段
     * http://localhost:8000/redis/hash
     */
    @RequestMapping("/hash")
    public Map<String, String> hash() {
        String key = "sample-hash-1";
        redisCommands.stringCommands().del(key);
        redisCommands.stringCommands().hset(key, "field1", "value1");
        redisCommands.stringCommands().hset(key, "field2", "value2");
        Map<String, String> result = redisCommands.stringCommands().hgetall(key);
        logger.info("RedisController | hash: " + result);
        return result;
    }

    /**
     * List: 写入并读取
     * http://localhost:8000/redis/list
     */
    @RequestMapping("/list")
    public List<String> list() {
        String key = "sample-list-1";
        redisCommands.stringCommands().del(key);
        redisCommands.stringCommands().rpush(key, "a", "b", "c");
        List<String> result = redisCommands.stringCommands().lrange(key, 0, -1);
        logger.info("RedisController | list: " + result);
        return result;
    }

    /**
     * Set: 写入并读取
     * http://localhost:8000/redis/set
     */
    @RequestMapping("/set")
    public List<String> set() {
        String key = "sample-set-1";
        redisCommands.stringCommands().del(key);
        redisCommands.stringCommands().sadd(key, "a", "b", "c");
        List<String> result = new ArrayList<>(redisCommands.stringCommands().smembers(key));
        result.sort(String::compareTo);
        logger.info("RedisController | set: " + result);
        return result;
    }

    /**
     * ZSet: 写入并读取(成员:分数)
     * http://localhost:8000/redis/zset
     */
    @RequestMapping("/zset")
    public List<String> zset() {
        String key = "sample-zset-1";
        redisCommands.stringCommands().del(key);
        redisCommands.stringCommands().zadd(key, 1, "one");
        redisCommands.stringCommands().zadd(key, 2, "two");
        redisCommands.stringCommands().zadd(key, 3, "three");
        List<ScoredValue<String>> values = redisCommands.stringCommands().zrangeWithScores(key, 0, -1);
        List<String> result = new ArrayList<>();
        for (ScoredValue<String> value : values) {
            result.add(value.getValue() + ":" + value.getScore());
        }
        logger.info("RedisController | zset: " + result);
        return result;
    }

    /**
     * TTL: 设置带过期时间的Key并查询剩余过期时间(秒)
     * http://localhost:8000/redis/ttl
     */
    @RequestMapping("/ttl")
    public String ttl() {
        String key = "sample-ttl-1";
        redisCommands.stringCommands().setex(key, 60, "expire-in-60s");
        Long ttl = redisCommands.stringCommands().ttl(key);
        String value = redisCommands.stringCommands().get(key);
        return "value=" + value + ",ttl=" + ttl;
    }

    /**
     * Lua脚本: 原子自增
     * http://localhost:8000/redis/lua?key=sample-lua-1
     */
    @RequestMapping("/lua")
    public String lua(@RequestParam(defaultValue = "sample-lua-1") String key) {
        Long result = redisCommands.stringCommands().eval(
                "return redis.call('incr', KEYS[1])",
                ScriptOutputType.INTEGER,
                new String[]{key});
        logger.info("RedisController | lua incr: " + result);
        return String.valueOf(result);
    }

}
