package de.learnlib.benchmarking.util.filter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import io.avaje.inject.aop.Aspect;

@Aspect
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.CLASS)
public @interface Transactional {}
