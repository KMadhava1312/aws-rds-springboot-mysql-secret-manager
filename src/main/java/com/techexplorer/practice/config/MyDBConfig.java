package com.techexplorer.practice.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

@Configuration
public class MyDBConfig {

	@Value("${aws.region}")
	private String awsRegion;

	@Value("${aws.secretsmanager.secret-name}")
	private String secretName;

	@Bean
	public DataSource dataSource() throws Exception {

		// 1. Retrieve secret from AWS Secrets Manager
		String secret = getSecret();

		// 2. Parse JSON secret
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode secretNode = objectMapper.readTree(secret);

		String username = secretNode.get("username").asText();
		String password = secretNode.get("password").asText();
		String host = secretNode.get("host").asText();
		String port = secretNode.get("port").asText();
		String dbName = secretNode.get("dbname").asText();

		// 3. Configure HikariCP DataSource
		HikariDataSource dataSource = new HikariDataSource();

		dataSource.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + dbName);

		dataSource.setUsername(username);
		dataSource.setPassword(password);
		dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");

		return dataSource;
	}

	private String getSecret() {

		// 4. Connect to AWS Secrets Manager
		try (SecretsManagerClient client = SecretsManagerClient.builder().region(Region.of(awsRegion))
				.credentialsProvider(DefaultCredentialsProvider.create()).build()) {

			GetSecretValueRequest request = GetSecretValueRequest.builder().secretId(secretName).build();

			GetSecretValueResponse response = client.getSecretValue(request);

			return response.secretString();
		}
	}
}
