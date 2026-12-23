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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class AccordionPanelStaticDataSourceTest extends BaseDataSourceTest {

  private AccordionPanelStaticDataSource panelDataSource;
  private Map<String, Object> properties = new HashMap<>();

  @Override
  public void doComponentSetup() {
    properties.put("panelTitle", "Authored Panel");
    Resource resource = context.create().resource("/content/page/jcr:content/accordion/panel-1",
        properties);
    Map<String, Object> textProperties = new HashMap<>();
    textProperties.put("text", "First");
    context.create().resource("/content/page/jcr:content/accordion/panel-1/text-1",
        textProperties);
    textProperties.put("text", "Second");
    context.create().resource("/content/page/jcr:content/accordion/panel-1/text-2",
        textProperties);
    context.request().setResource(resource);
    panelDataSource = context.request().adaptTo(AccordionPanelStaticDataSource.class);
  }

  @Override
  public void doComponentTypeSetup() {
    // nothing.
  }

  @Override
  public void testToSyntheticResource() {
    assertNotNull(panelDataSource.toSyntheticResource(context.resourceResolver(), "/test"));
  }

  @Test
  public void testGetChildrenReturnsAuthoredJcrChildren() {
    List<Resource> children = panelDataSource.getChildren();
    assertEquals(2, children.size());
    assertEquals("text-1", children.get(0).getName());
    assertEquals("text-2", children.get(1).getName());
  }

  @Test
  public void testGetChildElementsIsEmpty() {
    assertEquals(0, panelDataSource.getChildElements().size());
  }

  @Test
  public void testGetTitle() {
    assertEquals("Authored Panel", panelDataSource.getTitle());
  }
}
