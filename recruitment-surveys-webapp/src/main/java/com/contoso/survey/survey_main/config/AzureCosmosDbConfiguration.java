package com.contoso.survey.survey_main.config;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.cosmos.CosmosClientBuilder;
import com.azure.spring.data.cosmos.repository.config.EnableCosmosRepositories;
import com.azure.spring.data.cosmos.config.AbstractCosmosConfiguration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@EnableCosmosRepositories(basePackages = "com.contoso.survey.survey_main.repository")
public class AzureCosmosDbConfiguration extends AbstractCosmosConfiguration {

    @Value("${azure.cosmosdb.uri}")
    private String uri;

    @Value("${azure.cosmosdb.key}")
    private String key;

    @Value("${azure.cosmosdb.database}")
    private String dbName;

    @Override
    protected String getDatabaseName() {
        return dbName;
    }

    /**
     * CosmosClientBuilder using Azure Identity authentication
     */
    @Bean
    public CosmosClientBuilder getCosmosClientBuilder() {
        return new CosmosClientBuilder()
                .endpoint(uri)
                //.credential(new DefaultAzureCredentialBuilder().build())
                .key(key)
                .directMode();
    }    
}
