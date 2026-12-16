/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of LearnLib <https://learnlib.de>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.learnlib.benchmarking.util.filter;

import java.lang.reflect.Method;

import io.avaje.inject.Bean;
import io.avaje.inject.Factory;
import io.avaje.inject.Prototype;
import io.avaje.inject.aop.AspectProvider;
import io.avaje.inject.aop.Invocation;
import io.avaje.inject.aop.MethodInterceptor;
import io.avaje.jex.http.Context;
import io.avaje.jex.http.HttpFilter;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

@Singleton
@Factory
public class TransactionFilter implements AspectProvider<Transactional>, MethodInterceptor, HttpFilter {

    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory("pu", System.getProperties());
    private static final ScopedValue<EntityManager> SCOPED_EM = ScopedValue.newInstance();

    @Override
    public void filter(Context ctx, FilterChain chain) {
        try (EntityManager em = EMF.createEntityManager()) {
            ScopedValue.where(SCOPED_EM, em).run(chain::proceed);
        }
    }

    @Override
    public MethodInterceptor interceptor(Method method, Transactional annotation) {
        return this;
    }

    @Override
    public void invoke(Invocation invocation) throws Throwable {
        @SuppressWarnings("PMD.CloseResource") // this call doesn't open a new resource
        final EntityManager em = SCOPED_EM.get();
        final EntityTransaction tx = em.getTransaction();
        boolean succeeded = false;
        try {
            tx.begin();
            Object result = invocation.invoke();
            tx.commit();
            invocation.result(result);
            succeeded = true; // sneaky way of preventing "catch (Exception e)"
        } finally {
            if (!succeeded && tx.isActive()) {
                tx.rollback();
            }
        }
    }

    @Bean
    @Prototype
    public EntityManager currentEntityManager() {
        return SCOPED_EM.get();
    }
}
