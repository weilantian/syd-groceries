package com.practice09group04.backend.bank.configuration;

import com.practice09group04.backend.bank.entity.Account;
import com.practice09group04.backend.bank.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;



@Configuration
public class LoadDatabaseConfiguration {

    private static final Logger log = LoggerFactory.getLogger(LoadDatabaseConfiguration.class);

    @Bean
    CommandLineRunner initDatabase(
            AccountRepository accountRepository
    ) {
        return args -> {
            //Check if store account exists, if not create the store account

            if (!accountRepository.existsById(0L)) {
               Account storeAccount = Account.builder()
                       .accountNumber(0)
                       .pin("888")
                       .organizationName("Store Pty Ltd")
                       .build();

               accountRepository.save(storeAccount);
               log.info("Saved Account {}", storeAccount);

            }

            if (!accountRepository.existsById(1L)) {
                Account userAccount = Account.builder()
                        .balance(10000)
                        .accountNumber(1)
                        .pin("888")
                        .version(888)
                        .build();

                accountRepository.save(userAccount);
                log.info("Saved Account {}", userAccount);
            }

        };
    }
}
