package com.hk.basicdata.calendar.config;

import com.hk.basicdata.calendar.service.excel.ExceptionCalendarExcelService;
import com.hk.basicdata.calendar.service.impl.ExceptionCalendarServiceImpl;
import com.hk.basicdata.period.service.impl.PlanPeriodServiceImpl;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Role;
import org.springframework.core.PriorityOrdered;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.interceptor.BeanFactoryTransactionAttributeSourceAdvisor;

/**
 * 日历源数据使用数据库自动提交，排除公共父类继承的事务切面。
 *
 * @author hk
 * @date 2026-11-19 18:00:00
 */
@Configuration(proxyBeanMethods = false)
public class CalendarAutoCommitConfiguration {

    /**
     * 仅排除异常日历、异常导入及计划周期服务，保留其他业务的公共事务行为。
     *
     * @return 事务切面范围定制器
     */
    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public static CalendarAdvisorCustomizer calendarAutoCommitAdvisorCustomizer() {
        return new CalendarAdvisorCustomizer();
    }

    /**
     * 在自动代理创建器加载事务切面之前注册排除规则。
     *
     * @author hk
     * @date 2026-11-19 15:00:00
     */
    static class CalendarAdvisorCustomizer implements BeanPostProcessor, PriorityOrdered {

        /**
         * 优先注册，防止事务切面提前初始化。
         *
         * @return 最高优先级
         */
        @Override
        public int getOrder() {
            return HIGHEST_PRECEDENCE;
        }

        /**
         * 缩小声明式事务的类匹配范围，避免继承注解重新开启事务。
         *
         * @param bean 当前初始化对象
         * @param beanName 对象名称
         * @return 原对象
         */
        @Override
        public Object postProcessBeforeInitialization(Object bean, String beanName) {
            if (bean instanceof BeanFactoryTransactionAttributeSourceAdvisor advisor) {
                var original = advisor.getPointcut().getClassFilter();
                advisor.setClassFilter(type -> original.matches(type)
                        && !ExceptionCalendarServiceImpl.class.isAssignableFrom(type)
                        && !ExceptionCalendarExcelService.class.isAssignableFrom(type)
                        && !PlanPeriodServiceImpl.class.isAssignableFrom(type));
            }
            return bean;
        }
    }
}
