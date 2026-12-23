package io.kestros.cms.components.basic.core.content.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseDataSourceComponentTest;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class TableDataSourceComponentTest extends BaseDataSourceComponentTest {

  private static final String TABLE_PATH = "/content/sites/test/jcr:content/table";

  private TableDataSourceComponent table;

  @Override
  public Map<String, Map<String, String>> getDataSourceMap() {
    final Map<String, Map<String, String>> dataSourceMap = super.getDataSourceMap();
    final Map<String, String> tableDataSources = new HashMap<>();
    tableDataSources.put("default",
        "io.kestros.cms.components.basic.core.content.table.TableStaticDataSource");
    dataSourceMap.put(KestrosTable.RESOURCE_TYPE, tableDataSources);
    return dataSourceMap;
  }

  @Override
  public String getResourceType() {
    return KestrosTable.RESOURCE_TYPE;
  }

  @Override
  public void doComponentSetup() {
    table = createTable("default", false);
  }

  private TableDataSourceComponent createTable(final String dataSource, final boolean withRows) {
    final Map<String, Object> properties = new HashMap<>();
    properties.put("sling:resourceType", KestrosTable.RESOURCE_TYPE);
    if (dataSource != null) {
      properties.put("kes:datasource", dataSource);
    }
    final Resource resource = context.create().resource(TABLE_PATH, properties);
    if (withRows) {
      addHeaderAndRows();
    }
    context.request().setResource(resource);
    return context.request().adaptTo(TableDataSourceComponent.class);
  }

  private void addHeaderAndRows() {
    final Map<String, Object> headerProperties = new HashMap<>();
    headerProperties.put("sling:resourceType", KestrosTableHeader.RESOURCE_TYPE);
    context.create().resource(TABLE_PATH + "/header-1", headerProperties);
    final Map<String, Object> rowProperties = new HashMap<>();
    rowProperties.put("sling:resourceType", KestrosTableRow.RESOURCE_TYPE);
    context.create().resource(TABLE_PATH + "/row-1", rowProperties);
    context.create().resource(TABLE_PATH + "/row-2", rowProperties);
  }

  private void replaceTable(final String dataSource) throws Exception {
    context.resourceResolver().delete(context.resourceResolver().getResource(TABLE_PATH));
    table = createTable(dataSource, true);
  }

  @Override
  public void testToSyntheticResource() {
    final Resource synthetic =
        table.toSyntheticResource(context.resourceResolver(), "/content/sites/test/jcr:content");
    assertNotNull(synthetic);
    assertEquals(KestrosTable.RESOURCE_TYPE, synthetic.getResourceType());
  }

  @Test
  public void testDefaultDataSource() throws Exception {
    replaceTable("default");

    assertTrue(table.getComponentData() instanceof TableStaticDataSource);
    assertEquals(1, table.getHeaderElements().size());
    assertEquals(2, table.getRowElements().size());
  }

  @Test
  public void testNoDataSourcePropertyUsesDefault() throws Exception {
    replaceTable(null);

    assertTrue(table.getComponentData() instanceof TableStaticDataSource);
    assertEquals(2, table.getRowElements().size());
  }

  /** #2751: content saved with the removed child-nodes datasource renders as a static table. */
  @Test
  public void testRemovedChildNodesDataSourceFallsBackToStaticTable() throws Exception {
    replaceTable("child-nodes");

    assertTrue(table.getComponentData() instanceof TableStaticDataSource);
    assertEquals(1, table.getHeaderElements().size());
    assertEquals(2, table.getRowElements().size());
  }

  @Test
  public void testUnknownDataSourceFallsBackToStaticTable() throws Exception {
    replaceTable("no-such-datasource");

    assertTrue(table.getComponentData() instanceof TableStaticDataSource);
    assertEquals(2, table.getRowElements().size());
  }
}
