package com.itheima.reggie.utils;

/**
 * 随机验证码工具类
 */
public class ValidateCodeUtils {

    /** 生成指定长度的随机数字验证码 */
    public static Integer generateValidateCode(int length) {
        int min = (int) Math.pow(10, length - 1);
        int max = (int) Math.pow(10, length) - 1;
        return (int) (Math.random() * (max - min) + min);
    }
}
