package io.kestros.cms.components.basic.core.content.table;

import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class TableStaticDataSource extends BaseContainerSlingModelDataSource
        implements KestrosTable {

  @Nonnull
  @Override
  public List<KestrosTableHeader> getHeaderElements() {
    return new ArrayList<>(getChildrenAsType(KestrosTableHeader.RESOURCE_TYPE,
        TableHeaderStaticDataSource.class));
  }

  @Nonnull
  @Override
  public List<KestrosTableRow> getRowElements() {
    return new ArrayList<>(getChildrenAsType(KestrosTableRow.RESOURCE_TYPE,
        TableRowStaticDataSource.class));
  }
}
