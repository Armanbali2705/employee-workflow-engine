package com.example.employee_workflow_engine.automation.config;

import org.quartz.spi.TriggerFiredBundle;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.boot.quartz.autoconfigure.SchedulerFactoryBeanCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;


@Configuration
public class QuartzJobConfig {

    @Bean
    public SchedulerFactoryBeanCustomizer quartzJobFactoryCustomizer(
            AutowireCapableBeanFactory beanFactory
    ) {
        return schedulerFactory -> schedulerFactory.setJobFactory(
                new AutowiringSpringBeanJobFactory(beanFactory)
        );
    }

    private static class AutowiringSpringBeanJobFactory
            extends SpringBeanJobFactory {

        private final AutowireCapableBeanFactory beanFactory;

        private AutowiringSpringBeanJobFactory(
                AutowireCapableBeanFactory beanFactory
        ) {
            this.beanFactory = beanFactory;
        }

        @Override
        protected Object createJobInstance(TriggerFiredBundle bundle)
                throws Exception {

            Object job = super.createJobInstance(bundle);
            beanFactory.autowireBean(job);

            return job;
        }
    }
}