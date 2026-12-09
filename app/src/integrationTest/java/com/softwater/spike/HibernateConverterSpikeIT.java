package com.softwater.spike;

import com.softwater.platform.api.money.Money;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class HibernateConverterSpikeIT {
    @TempDir
    Path migrations;

    @Test
    void validatesMigratedColumnFamiliesAndRoundTripsMoney() throws Exception {
        try (var database = new SpikePostgres(migrations)) {
            database.migrateThrough("identity");
            var dataSource = database.ownerDataSource();
            JpaPropertiesSpikeIT.jpaContext(dataSource).run(context -> {
                assertThat(context).hasNotFailed();
                var factory = context.getBean(EntityManagerFactory.class).unwrap(SessionFactory.class);
                assertThat(factory.getProperties()).containsEntry("hibernate.hbm2ddl.auto", "validate");
                assertThat(factory.getMetamodel().getEntities()).extracting(type -> type.getJavaType().getName())
                        .containsExactlyInAnyOrder(
                                JpaSpikeEntities.UuidSample.class.getName(),
                                JpaSpikeEntities.MoneySample.class.getName(),
                                JpaSpikeEntities.InstantSample.class.getName(),
                                JpaSpikeEntities.IntegerSample.class.getName(),
                                JpaSpikeEntities.BigintIdentitySample.class.getName(),
                                JpaSpikeEntities.JsonbSample.class.getName());

                var price = Money.of("12.50");
                var sample = new JpaSpikeEntities.MoneySample();
                sample.rental = price;
                factory.inTransaction(session -> session.persist(sample));
                assertThat(sample.id).isNotNull();

                var stored = JdbcClient.create(dataSource)
                        .sql("select rental from identity.package where id = :id")
                        .param("id", sample.id).query(BigDecimal.class).single();
                assertThat(stored).isEqualTo(new BigDecimal("12.50"));
                var reloaded = factory.fromTransaction(session ->
                        session.find(JpaSpikeEntities.MoneySample.class, sample.id).rental);
                assertThat(reloaded).isEqualTo(price);
            });
        }
    }
}
