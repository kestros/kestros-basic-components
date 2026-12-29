package io.kestros.cms.components.basic.core.content.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.google.common.base.Function;
import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;
import org.slf4j.LoggerFactory;

public class TableStaticDataSourceTest extends BaseDataSourceTest {

  private TableStaticDataSource dataSource;
  private Resource resource;

  private final Map<String, Object> headerProperties = new HashMap<>();
  private final Map<String, Object> rowProperties = new HashMap<>();
  private final Map<String, Object> otherProperties = new HashMap<>();

  @Override
  public void doComponentSetup() {
    headerProperties.put("sling:resourceType", KestrosTableHeader.RESOURCE_TYPE);
    rowProperties.put("sling:resourceType", KestrosTableRow.RESOURCE_TYPE);
    otherProperties.put("sling:resourceType", "kestros/commons/components/content/text");

    resource = context.create().resource("/content/page/jcr:content/table", new HashMap<>());
    context.request().setResource(resource);
    dataSource = context.request().adaptTo(TableStaticDataSource.class);
  }

  @Override
  public void testToSyntheticResource() {
    final Resource synthetic =
        dataSource.toSyntheticResource(context.resourceResolver(), "/content/page/jcr:content");
    assertEquals(KestrosTable.RESOURCE_TYPE, synthetic.getResourceType());
  }

  @Test
  public void testGetHeaderElements() {
    context.create().resource("/content/page/jcr:content/table/header-1", headerProperties);
    context.create().resource("/content/page/jcr:content/table/header-2", headerProperties);

    assertEquals(2, dataSource.getHeaderElements().size());
  }

  @Test
  public void testGetHeaderElementsWhenThereAreNone() {
    assertTrue(dataSource.getHeaderElements().isEmpty());
  }

  /** Only children whose resource type is the header type count; everything else is skipped. */
  @Test
  public void testGetHeaderElementsSkipsChildrenOfOtherTypes() {
    context.create().resource("/content/page/jcr:content/table/header-1", headerProperties);
    context.create().resource("/content/page/jcr:content/table/row-1", rowProperties);
    context.create().resource("/content/page/jcr:content/table/text-1", otherProperties);

    assertEquals(1, dataSource.getHeaderElements().size());
  }

  @Test
  public void testGetRowElements() {
    context.create().resource("/content/page/jcr:content/table/row-1", rowProperties);
    context.create().resource("/content/page/jcr:content/table/row-2", rowProperties);
    context.create().resource("/content/page/jcr:content/table/row-3", rowProperties);

    assertEquals(3, dataSource.getRowElements().size());
  }

  @Test
  public void testGetRowElementsWhenThereAreNone() {
    assertTrue(dataSource.getRowElements().isEmpty());
  }

  @Test
  public void testGetRowElementsSkipsChildrenOfOtherTypes() {
    context.create().resource("/content/page/jcr:content/table/row-1", rowProperties);
    context.create().resource("/content/page/jcr:content/table/header-1", headerProperties);
    context.create().resource("/content/page/jcr:content/table/text-1", otherProperties);

    assertEquals(1, dataSource.getRowElements().size());
  }

  @Test
  public void testGetHeaderElementsWhenHeadersHaveTheShortType() {
    createChild("name", "kestros/commons/components/content/table-header");
    createChild("row-1", "kestros/commons/components/content/table-row");
    createChild("value", KestrosTableHeader.RESOURCE_TYPE);
    createChild("comment", "kestros/commons/components/content/table-header");

    assertEquals(List.of("name", "value", "comment"), getNames(dataSource.getHeaderElements()));
  }

  @Test
  public void testGetRowElementsWhenRowsHaveTheShortType() {
    createChild("second-row", "kestros/commons/components/content/table-row");
    createChild("header-1", "kestros/commons/components/content/table-header");
    createChild("first-row", KestrosTableRow.RESOURCE_TYPE);
    createChild("last-row", "kestros/commons/components/content/table-row");

    assertEquals(List.of("second-row", "first-row", "last-row"),
        getNames(dataSource.getRowElements()));
  }

  @Test
  public void testGetElementsWhenTypesExtendTheHeaderAndRowTypes() {
    context.create().resource("/apps/site/components/header", "sling:resourceSuperType",
        "kestros/commons/components/content/table-header");
    context.create().resource("/apps/site/components/row", "sling:resourceSuperType",
        "kestros/commons/components/content/table-row");
    createChild("header-1", "site/components/header");
    createChild("row-1", "site/components/row");
    createChild("row-2", "site/components/row");

    assertEquals(List.of("header-1"), getNames(dataSource.getHeaderElements()));
    assertEquals(List.of("row-1", "row-2"), getNames(dataSource.getRowElements()));
  }

  @Test
  public void testGetElementsSkipsChildrenOfOtherTypesWhenTypesAreShort() {
    createChild("header-1", "kestros/commons/components/content/table-header");
    createChild("row-1", "kestros/commons/components/content/table-row");
    createChild("row-2", "kestros/commons/components/content/table-row");
    createChild("cell-1", "kestros/commons/components/content/table-cell");
    createChild("text-1", "kestros/commons/components/content/text");
    context.create().resource("/content/page/jcr:content/table/plain", "jcr:primaryType",
        "nt:unstructured");

    assertEquals(List.of("header-1"), getNames(dataSource.getHeaderElements()));
    assertEquals(List.of("row-1", "row-2"), getNames(dataSource.getRowElements()));
  }

  private static List<String> getNames(
      final List<? extends KestrosBasicComponentElement> elements) {
    return elements.stream().map(element -> element.getResource().getName()).collect(
        Collectors.toList());
  }

  private void createChild(final String name, final String resourceType) {
    context.create().resource("/content/page/jcr:content/table/" + name, "sling:resourceType",
        resourceType);
  }

  // ---------------------------------------------------------------------------------------------
  // The container helpers on BaseContainerSlingModelDataSource: getChildren walks the child
  // elements and converts synthetic ones, getChildrenAsType filters by resource type and
  // getChildrenOfType filters by Java type. Exercised here because TableStaticDataSource is a
  // concrete container.
  // ---------------------------------------------------------------------------------------------

  @Test
  public void testGetChildren() {
    context.create().resource("/content/page/jcr:content/table/header-1", headerProperties);
    context.create().resource("/content/page/jcr:content/table/row-1", rowProperties);

    assertNotNull(dataSource.getChildren());
  }

  @Test
  public void testGetChildrenAsTypeFiltersByResourceType() {
    context.create().resource("/content/page/jcr:content/table/header-1", headerProperties);
    context.create().resource("/content/page/jcr:content/table/row-1", rowProperties);
    context.create().resource("/content/page/jcr:content/table/text-1", otherProperties);

    assertEquals(1, dataSource.getChildrenAsType(KestrosTableRow.RESOURCE_TYPE,
        TableRowStaticDataSource.class).size());
  }

  @Test
  public void testGetChildrenAsTypeWhenNothingMatches() {
    context.create().resource("/content/page/jcr:content/table/text-1", otherProperties);

    assertTrue(dataSource.getChildrenAsType(KestrosTableRow.RESOURCE_TYPE,
        TableRowStaticDataSource.class).isEmpty());
  }

  /** One child is not turned into a model: it is skipped and the log names it. */
  @Test
  public void testGetChildrenAsTypeWarnsWithThePathOfAChildThatCannotBeAdapted() {
    createChild("row-1", KestrosTableRow.RESOURCE_TYPE);
    createChild("broken", KestrosTableRow.RESOURCE_TYPE);
    createChild("row-2", KestrosTableRow.RESOURCE_TYPE);
    context.registerAdapter(Resource.class, KestrosTableRow.class,
        (Function<Resource, KestrosTableRow>) child -> "broken".equals(child.getName()) ? null
            : child.adaptTo(TableRowStaticDataSource.class));
    final ch.qos.logback.classic.Logger logger =
        (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(
            BaseContainerSlingModelDataSource.class);
    final ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);

    final List<KestrosTableRow> rows;
    try {
      rows = dataSource.getChildrenAsType(KestrosTableRow.RESOURCE_TYPE, KestrosTableRow.class);
    } finally {
      logger.detachAppender(appender);
    }

    assertEquals(List.of("row-1", "row-2"), getNames(rows));
    assertEquals(1, appender.list.size());
    assertEquals(Level.WARN, appender.list.get(0).getLevel());
    assertEquals("Skipping child /content/page/jcr:content/table/broken: it could not be adapted "
        + "to KestrosTableRow.", appender.list.get(0).getFormattedMessage());
  }

  @Test
  public void testGetChildrenOfTypeFiltersByJavaType() {
    context.create().resource("/content/page/jcr:content/table/header-1", headerProperties);
    context.create().resource("/content/page/jcr:content/table/row-1", rowProperties);

    assertNotNull(dataSource.getChildrenOfType(KestrosTableRow.class));
  }

  @Test
  public void testGetChildrenOfTypeWhenThereAreNoChildren() {
    assertTrue(dataSource.getChildrenOfType(KestrosTableRow.class).isEmpty());
  }
}
