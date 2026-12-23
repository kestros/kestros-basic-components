/*
 *      Copyright (C) 2020  Kestros, Inc.
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package io.kestros.cms.components.basic.core.structure.accordion;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.structure.KestrosAccordionPanel;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Implementation of an accordion panel.
 */
public class KestrosAccordionPanelImpl extends BaseContainerSyntheticResource
    implements KestrosAccordionPanel {

  private final String title;
  private final Boolean expanded;
  private final Boolean disabled;
  private final String ariaLabel;
  private final List<KestrosBasicComponentElement> childElements;

  /**
   * Builds an accordion panel from the values it is given.
   *
   * @param title Title shown on the panel.
   * @param expanded Whether the panel starts expanded.
   * @param disabled Whether the panel can be opened.
   * @param ariaLabel ARIA label for the panel.
   * @param dataSource Datasource the element is built by.
   * @param resourcePrefix Prefix for the path of the synthetic resource.
   * @param forcedResourceName Name to force on the synthetic resource.
   * @throws ComponentConfigurationException The element could not be configured.
   */
  public KestrosAccordionPanelImpl(
      @Nonnull String title,
      @Nonnull Boolean expanded,
      @Nonnull Boolean disabled,
      @Nonnull String ariaLabel,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix, @Nullable String forcedResourceName)
      throws ComponentConfigurationException {
    this(title, expanded, disabled, ariaLabel, Collections.emptyList(), dataSource,
        resourcePrefix, forcedResourceName);
  }

  /**
   * Builds an accordion panel whose body renders the given child components.
   *
   * @param title Panel title.
   * @param expanded Whether the panel is expanded on load.
   * @param disabled Whether the panel is disabled.
   * @param ariaLabel ARIA label for the panel.
   * @param childElements Components rendered in the panel body.
   * @param dataSource Data source the panel is built from.
   * @param resourcePrefix Prefix for the synthetic resource name.
   * @param forcedResourceName Resource name to use, if any.
   * @throws ComponentConfigurationException The panel could not be configured.
   */
  public KestrosAccordionPanelImpl(
      @Nonnull String title,
      @Nonnull Boolean expanded,
      @Nonnull Boolean disabled,
      @Nonnull String ariaLabel,
      @Nonnull List<KestrosBasicComponentElement> childElements,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix, @Nullable String forcedResourceName)
      throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.title = title;
    this.expanded = expanded;
    this.disabled = disabled;
    this.ariaLabel = ariaLabel;
    this.childElements = new ArrayList<>(childElements);
  }

  @Nullable
  @Override
  public String getTitle() {
    return title;
  }

  @Nonnull
  @Override
  public Boolean isExpanded() {
    return expanded;
  }

  @Nonnull
  @Override
  public Boolean isDisabled() {
    return disabled;
  }

  @Nullable
  @Override
  public String getAriaLabel() {
    return ariaLabel;
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return new ArrayList<>(childElements);
  }
}
