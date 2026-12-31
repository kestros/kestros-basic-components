package io.kestros.cms.components.basic.core.content.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.core.BaseSyntheticTest;
import io.kestros.cms.components.basic.core.content.link.KestrosLinkImpl;
import io.kestros.cms.components.basic.core.lists.cardlist.CardListStaticDataSource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

/**
 * A cell filled with components by a data source still holds them once the row has read it back as
 * a model, which is what the table row view renders (#2761).
 */
public class SyntheticTableCellContentTest extends BaseSyntheticTest {

  private KestrosTableRowImpl row;

  @Override
  public void setupElement() throws ComponentConfigurationException {
    context.currentResource(context.create().resource("/content/parent"));
    final CardListStaticDataSource dataSource =
        context.request().adaptTo(CardListStaticDataSource.class);
    final KestrosBasicComponentElement link = new KestrosLinkImpl("Harborside United",
        "/clubs/harborside.html", null, AnchorTarget.SAME_WINDOW, null, null, null, null,
        dataSource, "link", "linkElement");
    final KestrosTableCell cell = new KestrosTableCellImpl(Collections.singletonList(link),
        dataSource, "tableCell", "cell");
    row = new KestrosTableRowImpl(Collections.singletonList(cell), dataSource, "row", "row");
  }

  @Override
  public void testToSyntheticResource() {
    assertEquals("/synthetics/parent/row",
        row.toSyntheticResource(getResourceResolver(), "/parent").getPath());
  }

  @Test
  public void testCellReadBackFromTheRowKeepsItsContent() {
    final TableRowStaticDataSource model = row.toSyntheticResource(getResourceResolver(),
        "/parent").adaptTo(TableRowStaticDataSource.class);
    assertNotNull(model);
    final List<Resource> cells = model.getCells();
    assertEquals(1, cells.size());

    final List<Resource> content = new ArrayList<>();
    cells.get(0).getChildren().forEach(content::add);
    assertEquals(1, content.size());
    assertEquals("Harborside United", content.get(0).getValueMap().get("text"));
    assertEquals("/clubs/harborside.html", content.get(0).getValueMap().get("href"));
  }

  @Test
  public void testCellReadBackKeepsItsOwnProperties() {
    final Resource cell = row.toSyntheticResource(getResourceResolver(), "/parent")
        .getChildren().iterator().next();
    final TableCellStaticDataSource model = cell.adaptTo(TableCellStaticDataSource.class);
    assertNotNull(model);
    assertEquals(KestrosTableCell.RESOURCE_TYPE, model.getResource().getResourceType());
    assertEquals(cell.getPath(), model.getResource().getPath());
    assertEquals(1, model.getCellContent().size());
  }
}
