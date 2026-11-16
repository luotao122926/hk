package com.hk.auth.config;

import com.google.code.kaptcha.text.impl.DefaultTextCreator;

import java.util.concurrent.ThreadLocalRandom;

/**
 * 数学验证码文本生成器。
 *
 * @author hk
 * @date 2026-08-26 11:00:00
 */
public class KaptchaTextCreator extends DefaultTextCreator {

    /**
     * 数学验证码可用数字。
     */
    private static final String[] NUMBERS = "0,1,2,3,4,5,6,7,8,9,10".split(",");

    /**
     * 生成数学表达式及其答案。
     *
     * @return 由展示表达式和答案组成的验证码文本
     */
    @Override
    public String getText() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int x = random.nextInt(10);
        int y = random.nextInt(10);
        int result;
        String expression;
        int operation = random.nextInt(3);
        if (operation == 0) {
            result = x * y;
            expression = NUMBERS[x] + "*" + NUMBERS[y];
        } else if (operation == 1 && x != 0 && y % x == 0) {
            result = y / x;
            expression = NUMBERS[y] + "/" + NUMBERS[x];
        } else if (operation == 2) {
            int maximum = Math.max(x, y);
            int minimum = Math.min(x, y);
            result = maximum - minimum;
            expression = NUMBERS[maximum] + "-" + NUMBERS[minimum];
        } else {
            result = x + y;
            expression = NUMBERS[x] + "+" + NUMBERS[y];
        }
        return expression + "=?@" + result;
    }
}
