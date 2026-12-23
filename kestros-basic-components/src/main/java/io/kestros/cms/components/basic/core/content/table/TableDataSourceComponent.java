package io.kestros.cms.components.basic.core.content.table;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerDataSourceComponent;
import io.kestros.cms.components.basic.core.LogUtils;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class TableDataSourceComponent extends BaseContainerDataSourceComponent<KestrosTable>
    implements KestrosTable {

  private static final Logger LOG = LoggerFactory.getLogger(TableDataSourceComponent.class);

  private KestrosTable tableData;

  /**
   * The table's data. A table whose {@code kes:datasource} names a datasource the table component
   * does not offer (one since removed from it, #2751) renders as the static table instead of
   * failing the page.
   *
   * @return The table's data.
   */
  @JsonIgnore
  @Nullable
  @Override
  public KestrosTable getComponentData() {
    if (tableData == null) {
      tableData = getDataSource() != null ? super.getComponentData() : getStaticFallback();
    }
    return tableData;
  }

  @Nullable
  private KestrosTable getStaticFallback() {
    final Resource resource = getResource();
    if (resource == null) {
      return null;
    }
    LOG.debug("Table {} names datasource '{}', which the table does not offer; rendering it as a"
            + " static table.", LogUtils.forLog(resource.getPath()),
        LogUtils.forLog(resource.getValueMap().get("kes:datasource", String.class)));
    final SlingHttpServletRequest request = getRequest();
    if (request != null) {
      return request.adaptTo(TableStaticDataSource.class);
    }
    return resource.adaptTo(TableStaticDataSource.class);
  }

  @Nonnull
  @Override
  public List<KestrosTableHeader> getHeaderElements() {
    return getComponentData().getHeaderElements();
  }

  @Nonnull
  @Override
  public List<KestrosTableRow> getRowElements() {
    return getComponentData().getRowElements();
  }
}
