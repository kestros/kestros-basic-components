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

package io.kestros.cms.components.basic.core.content.heading;

import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.Model;

/**
 * Datasource that builds a heading from the resource it is adapted from.
 */
@Model(adaptables = SlingHttpServletRequest.class)
public class HeadingStaticDataSource extends BaseSlingModelDataSource implements KestrosHeading {

  /**
   * Heading level used when the author never picked one.
   *
   * <p>This is the option the heading dialog marks selected, and the element the HTL falls back
   * to, so a heading saved before the field existed keeps rendering as it always did.
   */
  private static final String DEFAULT_HEADING_TYPE = "h1";

  @Nullable
  @Override
  public String getHeadingText() {
    return getResource().getValueMap().get("headingText", String.class);
  }

  /**
   * Heading element to render this heading as.
   *
   * <p>Declared @Nonnull by the interface, and it used to return the property straight out of the
   * value map, so a heading with no headingType handed null to every caller of a method that
   * promised one.
   *
   * @return The configured heading level, or h1.
   */
  @Nonnull
  @Override
  public String getHeadingType() {
    return getResource().getValueMap().get("headingType", DEFAULT_HEADING_TYPE);
  }
}
