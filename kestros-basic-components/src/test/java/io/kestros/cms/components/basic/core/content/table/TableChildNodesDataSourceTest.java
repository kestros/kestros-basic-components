package io.kestros.cms.components.basic.core.content.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import io.kestros.cms.siteadministration.application2.dialog.fields.general.TextFieldDialogComponentContext;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class TableChildNodesDataSourceTest extends BaseDataSourceTest {

  private TableChildNodesDataSource dataSource;
  private Resource resource;
  private int configuredCount;

  @Override
  public void doComponentSetup() {
    final Map<String, Object> row1 = new HashMap<>();
    row1.put("club", "Harborside");
    row1.put("pos", 1L);
    row1.put("pts", 45L);
    context.create().resource("/content/data/standings/row1", row1);
    final Map<String, Object> row2 = new HashMap<>();
    row2.put("club", "Riverside");
    row2.put("pos", 2L);
    row2.put("pts", 38L);
    context.create().resource("/content/data/standings/row2", row2);

    final Map<String, Object> props = new HashMap<>();
    props.put("dataPath", "/content/data/standings");
    props.put("columns", new String[] {"pos", "club", "pts"});
    props.put("headers", new String[] {"Pos", "Club", "Pts"});
    resource = context.create().resource("/content/page/jcr:content/table", props);
    context.request().setResource(resource);
    dataSource = context.request().adaptTo(TableChildNodesDataSource.class);
  }

  @Override
  public void testToSyntheticResource() {
    final Resource synthetic =
        dataSource.toSyntheticResource(context.resourceResolver(), "/content/page/jcr:content");
    assertEquals(KestrosTable.RESOURCE_TYPE, synthetic.getResourceType());
  }

  @Test
  public void testGetRowElements() {
    assertEquals(2, dataSource.getRowElements().size());
  }

  @Test
  public void testGetRowElementsCells() {
    assertEquals(3, dataSource.getRowElements().get(0).getCellElements().size());
    assertEquals("1", dataSource.getRowElements().get(0).getCellElements().get(0).getText());
    assertEquals("Harborside",
        dataSource.getRowElements().get(0).getCellElements().get(1).getText());
    assertEquals("45", dataSource.getRowElements().get(0).getCellElements().get(2).getText());
  }

  @Test
  public void testGetHeaderElements() {
    assertEquals(3, dataSource.getHeaderElements().size());
    assertEquals("Pos", dataSource.getHeaderElements().get(0).getText());
    assertEquals("Club", dataSource.getHeaderElements().get(1).getText());
  }

  @Test
  public void testGetRowElementsWhenDataPathHasUnresolvedPlaceholder() {
    // {team} with no matching route parameter resolves to empty -> path misses -> no rows, no crash.
    final Map<String, Object> props = new HashMap<>();
    props.put("dataPath", "/content/data/teams/{team}/results");
    props.put("columns", new String[] {"pos"});
    final Resource dyn = context.create().resource("/content/page/jcr:content/tabledyn", props);
    context.request().setResource(dyn);
    final TableChildNodesDataSource dynDataSource =
        context.request().adaptTo(TableChildNodesDataSource.class);
    assertEquals(0, dynDataSource.getRowElements().size());
  }

  @Test
  public void testGetRowElementsWhenNoDataPath() {
    final Resource bare = context.create().resource("/content/page/jcr:content/table2",
        new HashMap<>());
    context.request().setResource(bare);
    final TableChildNodesDataSource emptyDataSource =
        context.request().adaptTo(TableChildNodesDataSource.class);
    assertEquals(0, emptyDataSource.getRowElements().size());
  }

  /** With no headers property configured, the header list is empty rather than null. */
  @Test
  public void testGetHeaderElementsWhenNoHeadersAreConfigured() {
    final Map<String, Object> props = new HashMap<>();
    props.put("dataPath", "/content/data/standings");
    props.put("columns", new String[] {"pos", "club"});
    final Resource componentResource =
        context.create().resource("/content/page/jcr:content/table-no-headers", props);
    context.request().setResource(componentResource);

    assertTrue(context.request().adaptTo(TableChildNodesDataSource.class)
        .getHeaderElements().isEmpty());
  }

  /** dataPath and columns are both required; missing either yields no rows. */
  @Test
  public void testGetRowElementsWhenNoDataPathIsConfigured() {
    final Map<String, Object> props = new HashMap<>();
    props.put("columns", new String[] {"pos", "club"});
    final Resource componentResource =
        context.create().resource("/content/page/jcr:content/table-no-path", props);
    context.request().setResource(componentResource);

    assertTrue(context.request().adaptTo(TableChildNodesDataSource.class)
        .getRowElements().isEmpty());
  }

  @Test
  public void testGetRowElementsWhenNoColumnsAreConfigured() {
    final Map<String, Object> props = new HashMap<>();
    props.put("dataPath", "/content/data/standings");
    final Resource componentResource =
        context.create().resource("/content/page/jcr:content/table-no-columns", props);
    context.request().setResource(componentResource);

    assertTrue(context.request().adaptTo(TableChildNodesDataSource.class)
        .getRowElements().isEmpty());
  }

  /** A dataPath with no placeholder skips the resolution step entirely. */
  @Test
  public void testGetRowElementsWithAPlainDataPath() {
    final Map<String, Object> props = new HashMap<>();
    props.put("dataPath", "/content/data/standings");
    props.put("columns", new String[] {"pos"});
    final Resource componentResource =
        context.create().resource("/content/page/jcr:content/table-plain-path", props);
    context.request().setResource(componentResource);

    assertEquals(2, context.request().adaptTo(TableChildNodesDataSource.class)
        .getRowElements().size());
  }

  /**
   * The authoring dialog stores columns and headers as one comma separated string, so a single
   * value is split rather than treated as one column.
   */
  @Test
  public void testGetRowElementsWithCommaSeparatedColumns() {
    final Map<String, Object> props = new HashMap<>();
    props.put("dataPath", "/content/data/standings");
    props.put("columns", "pos, club, pts");
    props.put("headers", "Pos, Club, Pts");
    final Resource componentResource =
        context.create().resource("/content/page/jcr:content/table-csv", props);
    context.request().setResource(componentResource);
    final TableChildNodesDataSource csvDataSource =
        context.request().adaptTo(TableChildNodesDataSource.class);

    assertEquals(3, csvDataSource.getHeaderElements().size());
    assertEquals("Club", csvDataSource.getHeaderElements().get(1).getText());
    assertEquals(3, csvDataSource.getRowElements().get(0).getCellElements().size());
    assertEquals("Harborside",
        csvDataSource.getRowElements().get(0).getCellElements().get(1).getText());
  }

  /**
   * The Configure window shows a stored list as one text, and saving it unchanged leaves a list
   * holding only that text. The table must keep its headers.
   */
  @Test
  public void testGetHeaderElementsWhenListIsSavedUnchanged() {
    for (String[] list : new String[][]{{"Pos", "Club", "Pts"}, {"Goals, for", "Pts"},
        {"Goals\\", "Pts"}, {"Goals\\, for", "Pts"}, {"Pos", "", "Pts"}, {"Pos", "Club", ""}}) {
      assertEquals(Arrays.asList(list), headersOf(list));
      final String shown = shownInConfigureWindow("headers", list);
      assertEquals(shown, Arrays.asList(list), headersOf(new String[] {shown}));
    }
  }

  @Test
  public void testGetRowElementsWhenListIsSavedUnchanged() {
    final Map<String, Object> row = new HashMap<>();
    row.put("goals, for", 7L);
    row.put("pts", 45L);
    context.create().resource("/content/data/goals/row1", row);
    final String[] list = {"goals, for", "pts"};

    assertEquals(Arrays.asList("7", "45"), cellsOf(list));
    assertEquals(Arrays.asList("7", "45"),
        cellsOf(new String[] {shownInConfigureWindow("columns", list)}));
  }

  /** A text that was never a list separates at every comma and keeps its backslashes. */
  @Test
  public void testGetHeaderElementsWhenTextHasBackslashes() {
    assertEquals(Arrays.asList("Goals\\", "for", "Pts\\"), headersOf("Goals\\, for, Pts\\"));
    assertEquals(Arrays.asList("Pos", "Club"), headersOf("Pos, Club,"));
  }

  private List<String> headersOf(final Object stored) {
    return tableWith("headers", stored).getHeaderElements().stream()
        .map(KestrosTableHeader::getText).collect(Collectors.toList());
  }

  private List<String> cellsOf(final Object stored) {
    return tableWith("columns", stored).getRowElements().get(0).getCellElements().stream()
        .map(KestrosTableCell::getText).collect(Collectors.toList());
  }

  private TableChildNodesDataSource tableWith(final String name, final Object stored) {
    context.request().setResource(configured(name, stored));
    return context.request().adaptTo(TableChildNodesDataSource.class);
  }

  /** The text a text field of the Configure window shows for a stored value. */
  private String shownInConfigureWindow(final String name, final Object stored) {
    final Map<String, Object> field = new HashMap<>();
    field.put("name", name);
    context.request().setResource(
        context.create().resource("/field-" + configuredCount++, field));
    context.requestPathInfo().setSuffix(configured(name, stored).getPath());
    return context.request().adaptTo(TextFieldDialogComponentContext.class).getInitialValue();
  }

  private Resource configured(final String name, final Object stored) {
    final Map<String, Object> props = new HashMap<>();
    props.put("dataPath", "/content/data/goals");
    props.put(name, stored);
    return context.create().resource("/content/page/jcr:content/saved-" + configuredCount++, props);
  }
}
