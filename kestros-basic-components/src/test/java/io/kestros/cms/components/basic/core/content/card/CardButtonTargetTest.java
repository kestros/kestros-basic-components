package io.kestros.cms.components.basic.core.content.card;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import io.kestros.cms.assets.api.exceptions.AssetCollectionRetrievalException;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.core.BaseDataSourceComponentTest;
import io.kestros.cms.components.basic.core.content.button.ButtonDataSourceComponent;
import io.kestros.cms.components.basic.core.content.image.ImageDataSourceComponent;
import io.kestros.commons.structuredslingmodels.utils.SlingModelUtils;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

/**
 * A card with a button label and link, read the way the page reads it: the card builds its button,
 * and the button's own component reads that button back.
 */
public class CardButtonTargetTest extends BaseDataSourceComponentTest {

  private final Map<String, Object> properties = new HashMap<>();

  @Override
  public void doComponentSetup() throws AssetCollectionRetrievalException {
    setupSamplePage("/content/page", null);
    setUpSampleCollection("/content/assets/collection");
    properties.put("sling:resourceType", KestrosCard.RESOURCE_TYPE);
    properties.put("kes:datasource", "default");
    properties.put("description", "Test Description");
    properties.put("href", "/some/path");
    properties.put("text", "Button");
  }

  @Override
  public String getResourceType() {
    return KestrosCard.RESOURCE_TYPE;
  }

  @Override
  public void testToSyntheticResource() {
    Resource button = buttonOf(card());
    assertEquals("/some/path", button.getValueMap().get("href", String.class));
    assertEquals("Button", printedButton(button).getText());
  }

  @Test
  public void testButtonOpensInANewTabWhenTheCardSaysSo() {
    properties.put("openInNewTab", true);
    Resource button = buttonOf(card());

    assertEquals("_blank", button.getValueMap().get("target", String.class));
    assertEquals("_blank", printedButton(button).getTargetAsString());
  }

  @Test
  public void testButtonOpensInTheSameTabWhenTheCardDoesNotSaySo() {
    Resource button = buttonOf(card());

    assertEquals("_self", button.getValueMap().get("target", String.class));
    assertEquals("_self", printedButton(button).getTargetAsString());
  }

  // The card's picture takes the card's link and its new-tab setting.
  @Test
  public void testLinkedPictureOpensInANewTabWhenTheCardSaysSo() {
    registerAssetRetrievalService();
    properties.put("imagePath", "/content/assets/collection/asset-1");
    properties.put("openInNewTab", true);

    context.request().setResource(card().getImage());
    ImageDataSourceComponent image = context.request().adaptTo(ImageDataSourceComponent.class);

    assertNotNull(image);
    assertEquals("_blank", image.getTargetAsString());
  }

  private CardDataSourceComponent card() {
    Resource resource = context.create().resource("/content/page/jcr:content/static/card",
        properties);
    context.request().setResource(resource);
    CardDataSourceComponent card = context.request().adaptTo(CardDataSourceComponent.class);
    assertNotNull(card);
    return card;
  }

  private Resource buttonOf(CardDataSourceComponent card) {
    return SlingModelUtils.getChildrenAsBaseResource(card.getButtonGroup()).get(0).getResource();
  }

  // The button as its view reads it.
  private ButtonDataSourceComponent printedButton(Resource button) {
    context.request().setResource(button);
    ButtonDataSourceComponent printed = context.request().adaptTo(ButtonDataSourceComponent.class);
    assertNotNull(printed);
    return printed;
  }
}
