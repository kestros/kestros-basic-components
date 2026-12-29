package io.kestros.cms.components.basic.core.content.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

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
    createChild("header-1", "kestros/commons/components/content/table-header");
    createChild("header-2", KestrosTableHeader.RESOURCE_TYPE);
    createChild("row-1", "kestros/commons/components/content/table-row");

    assertEquals(2, dataSource.getHeaderElements().size());
  }

  @Test
  public void testGetRowElementsWhenRowsHaveTheShortType() {
    createChild("row-1", "kestros/commons/components/content/table-row");
    createChild("row-2", KestrosTableRow.RESOURCE_TYPE);
    createChild("header-1", "kestros/commons/components/content/table-header");

    assertEquals(2, dataSource.getRowElements().size());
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

    assertEquals(1, dataSource.getHeaderElements().size());
    assertEquals(2, dataSource.getRowElements().size());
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

    assertEquals(1, dataSource.getHeaderElements().size());
    assertEquals(2, dataSource.getRowElements().size());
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
