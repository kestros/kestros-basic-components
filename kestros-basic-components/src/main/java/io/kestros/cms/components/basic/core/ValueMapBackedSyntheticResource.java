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

package io.kestros.cms.components.basic.core;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nonnull;
import org.apache.sling.api.resource.ResourceMetadata;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.SyntheticResource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.wrappers.ValueMapDecorator;

/**
 * Synthetic resource that serves a fixed set of properties.
 *
 * <p>Both element base classes built this as an anonymous subclass of SyntheticResource, in
 * identical code. An anonymous class cannot be static, so each instance held a reference back to
 * the element that made it, and neither its constructor nor its getValueMap could carry a
 * nullability annotation.
 */
class ValueMapBackedSyntheticResource extends SyntheticResource {

  private final ValueMap valueMap;

  ValueMapBackedSyntheticResource(@Nonnull final ResourceResolver resourceResolver,
      @Nonnull final ResourceMetadata resourceMetadata, @Nonnull final String resourceType,
      @Nonnull final Map<String, Object> properties) {
    super(resourceResolver, resourceMetadata, resourceType);
    this.valueMap = new ValueMapDecorator(new HashMap<>(properties));
  }

  @Nonnull
  @Override
  public ValueMap getValueMap() {
    return valueMap;
  }
}
