package io.kestros.cms.components.basic.core.content.table;

import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.cms.components.basic.core.LogUtils;
import io.kestros.cms.sitebuilding.api.models.DynamicPageContext;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data-driven {@link KestrosTable} datasource: renders a table from a collection of structured data
 * nodes, mirroring {@link io.kestros.cms.components.basic.core.lists.cardlist.CardListChildPagesDataSource}
 * (which renders cards from child pages).
 *
 * <p>Configured on the component with:
 * <ul>
 *   <li>{@code dataPath} — path to the container whose child nodes are the rows.</li>
 *   <li>{@code columns} — ordered property names read from each data node into the row's cells.</li>
 *   <li>{@code headers} — ordered header labels (optional).</li>
 * </ul>
 * Rows/cells/headers are built programmatically as synthetic elements
 * ({@link KestrosTableRowImpl}/{@link KestrosTableCellImpl}/{@link KestrosTableHeaderImpl}) and fed to
 * the stock table component.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class TableChildNodesDataSource extends BaseContainerSlingModelDataSource
    implements KestrosTable {

  private static final Logger LOG = LoggerFactory.getLogger(TableChildNodesDataSource.class);

  private static final Pattern PLACEHOLDER = Pattern.compile("\\{([^}]+)}");

  /**
   * Substitutes {@code {name}} placeholders in the data path with dynamic-route parameters, so a
   * single table component on a dynamic page (e.g. {@code teams/{team}}) can resolve
   * per-request data (e.g. {@code dataPath = /content/data/sports-league/teams/{team}/results}).
   * Placeholders with no matching route parameter resolve to empty (the path then misses and the
   * table renders no rows).
   *
   * @param dataPath configured data path, possibly containing placeholders.
   * @return the resolved data path.
   */
  @Nonnull
  private String resolveDataPath(@Nonnull final String dataPath) {
    if (!dataPath.contains("{")) {
      return dataPath;
    }
    final DynamicPageContext context =
        getRequest() != null ? getRequest().adaptTo(DynamicPageContext.class) : null;
    final Matcher matcher = PLACEHOLDER.matcher(dataPath);
    final StringBuffer resolved = new StringBuffer();
    while (matcher.find()) {
      final String value = context != null ? context.getParameter(matcher.group(1)) : null;
      matcher.appendReplacement(resolved, Matcher.quoteReplacement(value != null ? value : ""));
    }
    matcher.appendTail(resolved);
    return resolved.toString();
  }

  /**
   * Reads a configured multi-value property. The authoring dialog stores {@code headers} and
   * {@code columns} as a single comma separated string, while content packages and tests supply a
   * real multi-value property; both are accepted. A list the dialog has saved holds one comma
   * separated entry, in which a comma can belong to a value (see {@link #splitSavedList}).
   * Separated entries are trimmed.
   *
   * @param name property name to read.
   * @return the configured values, or an empty array when the property is absent.
   */
  @Nonnull
  private String[] getMultiValue(@Nonnull final String name) {
    final String[] values = getResource().getValueMap().get(name, String[].class);
    if (values == null) {
      return new String[0];
    }
    if (values.length != 1) {
      return values;
    }
    final boolean isList = getResource().getValueMap().get(name) instanceof Object[];
    final String[] split = isList ? splitSavedList(values[0]) : values[0].split(",");
    for (int i = 0; i < split.length; i++) {
      split[i] = split[i].trim();
    }
    return split;
  }

  /**
   * Takes apart the text the dialog text field (TextFieldDialogComponentContext) shows for a stored
   * list. A comma after an odd number of backslashes belongs to the value, any other comma
   * separates. Of the backslashes directly before a comma, half are kept.
   *
   * @param text Text to take apart.
   * @return Values of the list.
   */
  @Nonnull
  private static String[] splitSavedList(@Nonnull final String text) {
    final List<String> values = new ArrayList<>();
    final StringBuilder value = new StringBuilder();
    int backslashes = 0;
    for (final char character : text.toCharArray()) {
      if (character == ',') {
        value.setLength(value.length() - backslashes + backslashes / 2);
      }
      if (character == ',' && backslashes % 2 == 0) {
        values.add(value.toString());
        value.setLength(0);
      } else {
        value.append(character);
      }
      backslashes = character == '\\' ? backslashes + 1 : 0;
    }
    values.add(value.toString());
    return values.toArray(new String[0]);
  }

  @Nonnull
  @Override
  public List<KestrosTableHeader> getHeaderElements() {
    final List<KestrosTableHeader> headers = new ArrayList<>();
    final String[] labels = getMultiValue("headers");
    for (int i = 0; i < labels.length; i++) {
      try {
        headers.add(new KestrosTableHeaderImpl(labels[i], this, "header" + i, "header" + i));
      } catch (final ComponentConfigurationException e) {
        LOG.warn("Unable to build table header '{}': {}", LogUtils.forLog(labels[i]),
            LogUtils.forLog(e.getMessage()));
      }
    }
    return headers;
  }

  @Nonnull
  @Override
  public List<KestrosTableRow> getRowElements() {
    final List<KestrosTableRow> rows = new ArrayList<>();
    final String configuredDataPath = getResource().getValueMap().get("dataPath", String.class);
    final String[] columns = getMultiValue("columns");
    if (configuredDataPath == null || columns.length == 0) {
      return rows;
    }
    final String dataPath = resolveDataPath(configuredDataPath);
    final Resource dataResource = getResourceResolver().getResource(dataPath);
    if (dataResource == null) {
      LOG.warn("Table dataPath {} not found.", LogUtils.forLog(dataPath));
      return rows;
    }
    int r = 0;
    for (final Resource node : dataResource.getChildren()) {
      final List<KestrosTableCell> cells = new ArrayList<>();
      for (int c = 0; c < columns.length; c++) {
        final Object value = node.getValueMap().get(columns[c]);
        final String text = value != null ? String.valueOf(value) : "";
        try {
          cells.add(new KestrosTableCellImpl(text, this, "r" + r + "c" + c, "r" + r + "c" + c));
        } catch (final ComponentConfigurationException e) {
          LOG.warn("Unable to build table cell: {}", LogUtils.forLog(e.getMessage()));
        }
      }
      try {
        rows.add(new KestrosTableRowImpl(cells, this, "row" + r, "row" + r));
      } catch (final ComponentConfigurationException e) {
        LOG.warn("Unable to build table row {}: {}", r, LogUtils.forLog(e.getMessage()));
      }
      r++;
    }
    return rows;
  }
}
