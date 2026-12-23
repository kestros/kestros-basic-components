package io.kestros.cms.components.basic.core.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.ArrayList;
import java.util.List;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.factory.ModelClassException;
import org.apache.sling.models.factory.ModelFactory;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.slf4j.LoggerFactory;

public class NavigationChildItemsTest {

  private static final String ITEM_TYPE = "kestros/test/navigation-item";

  @Rule
  public SlingContext context = new SlingContext();

  private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
  private ch.qos.logback.classic.Logger logger;

  @Before
  public void setUp() {
    logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(NavigationChildItems.class);
    appender.start();
    logger.addAppender(appender);
  }

  @After
  public void tearDown() {
    logger.detachAppender(appender);
  }

  @Test
  public void testChildWhoseModelFailsIsSkippedWithAWarningNamingItsPath() {
    Resource parent = context.create().resource("/content/nav/item");
    context.create().resource("/content/nav/item/one", "sling:resourceType", ITEM_TYPE);
    context.create().resource("/content/nav/item/broken", "sling:resourceType", ITEM_TYPE);
    context.create().resource("/content/nav/item/two", "sling:resourceType", ITEM_TYPE);
    ModelFactory modelFactory = mock(ModelFactory.class);
    when(modelFactory.createModel(any(Resource.class), eq(String.class))).thenAnswer(call -> {
      Resource child = call.getArgument(0);
      if (child.getPath().endsWith("/broken")) {
        throw new ModelClassException("no model");
      }
      return child.getPath();
    });

    List<String> items = NavigationChildItems.of(parent, ITEM_TYPE, String.class, modelFactory);

    assertEquals(List.of("/content/nav/item/one", "/content/nav/item/two"), items);
    List<String> warnings = warnings();
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0), warnings.get(0).contains("/content/nav/item/broken"));
  }

  @Test
  public void testChildThatCannotBeAdaptedIsSkippedWithAWarningNamingItsPath() {
    Resource parent = context.create().resource("/content/nav/item");
    context.create().resource("/content/nav/item/plain", "sling:resourceType", ITEM_TYPE);

    List<NavigationChildItemsTest> items = NavigationChildItems.of(parent, ITEM_TYPE,
        NavigationChildItemsTest.class, null);

    assertEquals(0, items.size());
    List<String> warnings = warnings();
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0), warnings.get(0).contains("/content/nav/item/plain"));
  }

  private List<String> warnings() {
    List<String> warnings = new ArrayList<>();
    for (ILoggingEvent event : appender.list) {
      if (Level.WARN.equals(event.getLevel())) {
        warnings.add(event.getFormattedMessage());
      }
    }
    return warnings;
  }
}
