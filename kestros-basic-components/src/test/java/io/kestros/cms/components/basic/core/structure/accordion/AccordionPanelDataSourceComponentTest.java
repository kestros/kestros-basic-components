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

import io.kestros.cms.assets.api.exceptions.AssetCollectionRetrievalException;
import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.structure.KestrosAccordionPanel;
import io.kestros.cms.components.basic.core.BaseDataSourceComponentTest;
import io.kestros.cms.components.basic.core.content.text.KestrosTextImpl;
import io.kestros.cms.components.basic.core.lists.cardlist.CardListStaticDataSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class AccordionPanelDataSourceComponentTest extends BaseDataSourceComponentTest {

  private AccordionPanelDataSourceComponent authoredPanel;
  private Map<String, Object> properties = new HashMap<>();

  @Override
  public String getResourceType() {
    return KestrosAccordionPanel.RESOURCE_TYPE;
  }

  @Override
  public void doComponentSetup() throws AssetCollectionRetrievalException {
    properties.put("sling:resourceType", KestrosAccordionPanel.RESOURCE_TYPE);
    properties.put("kes:datasource", "default");
    properties.put("panelTitle", "Authored Panel");
    Resource resource = context.create().resource(
        "/content/sites/page/jcr:content/accordion/panel-1", properties);
    Map<String, Object> textProperties = new HashMap<>();
    textProperties.put("text", "First");
    context.create().resource("/content/sites/page/jcr:content/accordion/panel-1/text-1",
        textProperties);
    textProperties.put("text", "Second");
    context.create().resource("/content/sites/page/jcr:content/accordion/panel-1/text-2",
        textProperties);
    context.request().setResource(resource);
    authoredPanel = context.request().adaptTo(AccordionPanelDataSourceComponent.class);
  }

  @Override
  public void testToSyntheticResource() {
    assertNotNull(authoredPanel.toSyntheticResource(context.resourceResolver(),
        "/synthetics/content/sites/page/jcr:content/accordion"));
  }

  @Test
  public void testGetChildrenWhenAuthored() {
    assertNotNull(authoredPanel);
    assertEquals("Authored Panel", authoredPanel.getTitle());
    List<Resource> children = authoredPanel.getChildren();
    assertEquals(2, children.size());
    assertEquals("First", children.get(0).getValueMap().get("text", String.class));
    assertEquals("Second", children.get(1).getValueMap().get("text", String.class));
  }

  @Test
  public void testGetChildrenWhenCodeBuilt() throws ComponentConfigurationException {
    Resource parent = context.create().resource("/content/sites/page/jcr:content/lorem");
    context.request().setResource(parent);
    CardListStaticDataSource dataSource = context.request().adaptTo(CardListStaticDataSource.class);
    List<KestrosBasicComponentElement> children = new ArrayList<>();
    children.add(new KestrosTextImpl("Body", dataSource, "panelText", "text"));
    KestrosAccordionPanelImpl panel = new KestrosAccordionPanelImpl("Code Panel", false, false,
        "Code Panel", children, dataSource, "accordionPanel", "panelElement");

    Resource syntheticPanel = panel.toSyntheticResource(context.resourceResolver(),
        "/content/sites/page/jcr:content/lorem");
    context.request().setResource(syntheticPanel);
    AccordionPanelDataSourceComponent component = context.request().adaptTo(
        AccordionPanelDataSourceComponent.class);

    assertNotNull(component);
    List<Resource> childResources = component.getChildren();
    assertEquals(1, childResources.size());
    assertEquals("Body", childResources.get(0).getValueMap().get("text", String.class));
  }
}
