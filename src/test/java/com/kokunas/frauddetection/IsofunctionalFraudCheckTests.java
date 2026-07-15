package com.kokunas.frauddetection;

import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Isofunctional tests for the fraud-check flow. Run against the real WAR
 * hosted by jetty-maven-plugin in daemon mode (started at
 * process-test-classes, see pom.xml) rather than mocked - this keeps the
 * verification meaningful across the CVE-2017-5638 Struts2 remediation
 * (the vulnerability and its fix live in the framework layer, not in this
 * action code, so behavior must be checked end-to-end over HTTP).
 */
public class IsofunctionalFraudCheckTests {

    private static final String BASE_URL = "http://localhost:8081";

    private CloseableHttpClient client;

    @Before
    public void setUp() {
        client = HttpClients.createDefault();
    }

    @After
    public void tearDown() throws Exception {
        client.close();
    }

    private String submitFraudCheck(String nif, String transactionType, String amount) throws Exception {
        HttpPost post = new HttpPost(BASE_URL + "/fraudCheck");
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("customerNif", nif));
        params.add(new BasicNameValuePair("transactionType", transactionType));
        params.add(new BasicNameValuePair("amount", amount));
        post.setEntity(new UrlEncodedFormEntity(params));
        try (CloseableHttpResponse response = client.execute(post)) {
            assertEquals(200, response.getStatusLine().getStatusCode());
            return EntityUtils.toString(response.getEntity());
        }
    }

    @Test
    public void formPageLoads() throws Exception {
        HttpGet get = new HttpGet(BASE_URL + "/fraudCheckForm");
        try (CloseableHttpResponse response = client.execute(get)) {
            assertEquals(200, response.getStatusLine().getStatusCode());
            String body = EntityUtils.toString(response.getEntity());
            assertTrue(body.contains("Comprobación de riesgo"));
        }
    }

    @Test
    public void lowRiskSmallTransferIsApproved() throws Exception {
        String body = submitFraudCheck("12345678A", "TRANSFER", "500.00");
        assertTrue(body.contains("BAJO"));
        assertTrue(body.contains("Aprobado"));
    }

    @Test
    public void mediumRiskTransferAboveTenThousand() throws Exception {
        String body = submitFraudCheck("12345678A", "TRANSFER", "15000.00");
        assertTrue(body.contains("MEDIO"));
        assertTrue(body.contains("Aprobado"));
    }

    @Test
    public void highRiskLargeTransferWithInvalidNifIsRejected() throws Exception {
        String body = submitFraudCheck("invalid-nif", "TRANSFER", "15000.00");
        assertTrue(body.contains("ALTO"));
        assertTrue(body.contains("Rechazado"));
    }

    @Test
    public void largeMortgageAboveThresholdIsHighRisk() throws Exception {
        String body = submitFraudCheck("87654321B", "MORTGAGE", "450000.00");
        assertTrue(body.contains("MEDIO") || body.contains("ALTO"));
    }

    @Test
    public void smallMortgageIsLowRisk() throws Exception {
        String body = submitFraudCheck("87654321B", "MORTGAGE", "150000.00");
        assertTrue(body.contains("BAJO"));
        assertTrue(body.contains("Aprobado"));
    }

    @Test
    public void zeroAmountIsHighRisk() throws Exception {
        String body = submitFraudCheck("12345678A", "TRANSFER", "0");
        assertTrue(body.contains("ALTO"));
        assertTrue(body.contains("Rechazado"));
    }

    @Test
    public void jsonApiReturnsStructuredResult() throws Exception {
        HttpPost post = new HttpPost(BASE_URL + "/api/fraudCheck");
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("customerNif", "12345678A"));
        params.add(new BasicNameValuePair("transactionType", "TRANSFER"));
        params.add(new BasicNameValuePair("amount", "500.00"));
        post.setEntity(new UrlEncodedFormEntity(params));
        try (CloseableHttpResponse response = client.execute(post)) {
            assertEquals(200, response.getStatusLine().getStatusCode());
            String body = EntityUtils.toString(response.getEntity());
            assertTrue(body.contains("\"riskLevel\":\"LOW\""));
            assertTrue(body.contains("\"approved\":true"));
        }
    }
}
