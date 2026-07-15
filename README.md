# Banco Kokunas - Fraud Guard

Fraud/credit-risk scoring microservice, called by
[bankdemo](https://github.com/kokunas/java-app-cve) before approving a
mortgage application or a fund transfer. Companion app for the IBM Concert
remediation-lifecycle demo.

Intentionally built on Apache Struts 2.3.30, vulnerable to
[CVE-2017-5638](https://nvd.nist.gov/vuln/detail/CVE-2017-5638) (the Jakarta
Multipart parser RCE used in the 2017 Equifax breach). The vulnerability
lives in the framework's default interceptor stack, which processes the
`Content-Type` header of every request - so any endpoint in an app built on
an affected `struts2-core` version is exploitable, not just file-upload
endpoints.

## Running locally

```
mvn jetty:run
```

Then visit `http://localhost:8081/fraudCheckForm`.

## Tests

```
mvn test
```

Runs the isofunctional suite (`src/test/java`) against a real instance of
the WAR, started automatically by `jetty-maven-plugin` in daemon mode
before the test phase.

## Remediation

Fixed by bumping `struts.version` in `pom.xml` to a patched release
(2.3.32+). See `../java-app-cve/concert-workflows/` for the Concert
Workflows that scan, remediate, and verify this repo as part of the shared
demo lifecycle.
