package api.runners;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.*;

/**
 * Runner principal de Cucumber para ejecutar los tests BDD.
 *
 * Ejecutar con:
 * - Todos los tests: mvn test
 * - Por tag: mvn test -Dcucumber.filter.tags="@smoke"
 * - Solo happy path: mvn test -Dcucumber.filter.tags="@happy-path"
 * - Solo validaciones: mvn test -Dcucumber.filter.tags="@validation"
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "api.steps")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, html:target/cucumber-reports/cucumber.html, json:target/cucumber-reports/cucumber.json")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "@nequi and not @ignore")
@ConfigurationParameter(key = SNIPPET_TYPE_PROPERTY_NAME, value = "camelcase")
public class CucumberTestRunner {
    // Runner configuration class - no code needed
}
