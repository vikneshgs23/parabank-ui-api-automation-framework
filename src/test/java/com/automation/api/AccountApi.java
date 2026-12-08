package com.automation.api;

import com.automation.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.math.BigDecimal;
import java.util.List;

import static io.restassured.RestAssured.given;

public class AccountApi {

    static {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    private RequestSpecification spec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("api.base.url"))
                .addHeader("Accept", "application/json")
                .build();
    }

    public Response getAccountResponse(String accountId) {
        return given().spec(spec()).when().get("/accounts/{id}", accountId);
    }

    public Account getAccount(String accountId) {
        Response response = getAccountResponse(accountId);
        response.then().statusCode(200);
        return response.as(Account.class, ObjectMapperType.JACKSON_2);
    }

    public List<Transaction> getTransactions(String accountId) {
        Response response = given().spec(spec()).when().get("/accounts/{id}/transactions", accountId);
        response.then().statusCode(200);
        return response.jsonPath().getList("", Transaction.class);
    }

    /** newAccountType: 0 = CHECKING, 1 = SAVINGS. The returned account's type confirms which one you got. */
    public Account createAccount(int customerId, int newAccountType, String fromAccountId) {
        Response response = given().spec(spec())
                .queryParam("customerId", customerId)
                .queryParam("newAccountType", newAccountType)
                .queryParam("fromAccountId", fromAccountId)
                .when().post("/createAccount");
        response.then().statusCode(200);
        return response.as(Account.class, ObjectMapperType.JACKSON_2);
    }

    public Response transfer(String fromAccountId, String toAccountId, BigDecimal amount) {
        return given().spec(spec())
                .queryParam("fromAccountId", fromAccountId)
                .queryParam("toAccountId", toAccountId)
                .queryParam("amount", amount.toPlainString())
                .when().post("/transfer");
    }
}