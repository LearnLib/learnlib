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
        var em = SCOPED_EM.get();
        var tx = em.getTransaction();
        try {
            tx.begin();
            Object result = invocation.invoke();
            tx.commit();
            invocation.result(result);
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    @Bean
    @Prototype
    public EntityManager currentEntityManager() {
        return SCOPED_EM.get();
    }
}
