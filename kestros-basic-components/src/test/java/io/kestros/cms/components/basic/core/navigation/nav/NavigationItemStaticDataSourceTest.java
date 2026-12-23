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

package io.kestros.cms.components.basic.core.navigation.nav;

import static org.junit.Assert.assertEquals;

import io.kestros.cms.assets.api.exceptions.AssetCollectionRetrievalException;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

/**
 * KestrosNavigationItem.isActive() is declared @Nonnull and both implementations returned null
 * from it, so anything unboxing the result threw. The interface now carries the default the
 * sibling top-navigation interface already used.
 */
public class NavigationItemStaticDataSourceTest extends BaseDataSourceTest {

  private NavigationItemStaticDataSource navigationItem;
  private Resource resource;
  private Map<String, Object> properties = new HashMap<>();

  @Override
  public void doComponentSetup() throws AssetCollectionRetrievalException {
  }

  @Override
  public void testToSyntheticResource() throws AssetCollectionRetrievalException {
  }

  @Test
  public void testIsActiveWhenTheHrefIsNotTheRequestedPage() {
    context.request().setPathInfo("/content/sites/test.html");
    properties.put("href", "/content/sites/other.html");
    resource = context.create().resource("/content/nav/item-inactive", properties);
    context.request().setResource(resource);
    navigationItem = context.request().adaptTo(NavigationItemStaticDataSource.class);

    assertEquals(Boolean.FALSE, navigationItem.isActive());
  }

  @Test
  public void testIsActiveWhenThereIsNoHref() {
    context.request().setPathInfo("/content/sites/test.html");
    resource = context.create().resource("/content/nav/item-no-href", properties);
    context.request().setResource(resource);
    navigationItem = context.request().adaptTo(NavigationItemStaticDataSource.class);

    assertEquals(Boolean.FALSE, navigationItem.isActive());
  }
}
