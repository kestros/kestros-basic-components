package io.kestros.cms.components.basic.core.content.card;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.kestros.cms.assets.api.exceptions.AssetCollectionRetrievalException;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosRichText;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class CardStaticDataSourceTest extends BaseDataSourceTest {
  private CardStaticDataSource cardStaticDataSource;
  private Resource resource;
  private Map<String, Object> properties = new HashMap<>();

  @Override
  public void doComponentTypeSetup() {
    Map<String, Object> properties = new HashMap<>();
    properties.put("jcr:primaryType", "kes:ComponentType");
    context.create().resource(KestrosCard.RESOURCE_TYPE, properties);
  }

  @Override
  public void doComponentSetup() throws AssetCollectionRetrievalException {
    properties.put("title", "Test Title");
    properties.put("description", "Test Description");
    properties.put("id", "id");
    properties.put("variations", new String[]{"variation1", "variation2", "variation3"});

    resource = context.create().resource("/content/card/static/card", properties);
    context.request().setResource(resource);

  }

  @Override
  public void testToSyntheticResource() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource.toSyntheticResource(context.resourceResolver(), "/test"));
  }

  @Test
  public void testGetTitle() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    properties.put("headingText", "Test Title");
    properties.put("headingType", "h3");
    resource = context.create().resource("/content/card/static/card2", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertEquals("Test Title",
            cardStaticDataSource.getTitle().getValueMap().get("headingText", String.class));
  }

  @Test
  public void testGetTitleWhenNoHeadingTypeOnCardOrList() {
    properties.put("headingText", "Test Title");
    resource = context.create().resource("/content/card/static/card-no-heading-type", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertNotNull(cardStaticDataSource.getTitleElement());
    assertNotNull(cardStaticDataSource.getTitle());
    assertEquals("Test Title", cardStaticDataSource.getTitleElement().getHeadingText());
    assertEquals("h2", cardStaticDataSource.getTitleElement().getHeadingType());
  }

  // A hand-built card picks its own level; the list's is not inherited. Danny, 2026-10-05:
  // "if building an adhoc card list, you can choose the header per card."
  @Test
  public void testGetTitleIgnoresTheListHeadingType() {
    Map<String, Object> listProperties = new HashMap<>();
    listProperties.put("headingType", "h3");
    context.create().resource("/content/card/inherit-list", listProperties);

    properties.put("headingText", "Test Title");
    resource = context.create().resource("/content/card/inherit-list/card", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertEquals("h2", cardStaticDataSource.getTitleElement().getHeadingType());
  }

  @Test
  public void testGetTitleWhenCardOverridesListHeadingType() {
    Map<String, Object> listProperties = new HashMap<>();
    listProperties.put("headingType", "h3");
    context.create().resource("/content/card/override-list", listProperties);

    properties.put("headingText", "Test Title");
    properties.put("headingType", "h5");
    resource = context.create().resource("/content/card/override-list/card", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertEquals("h5", cardStaticDataSource.getTitleElement().getHeadingType());
  }

  @Test
  public void testGetTitleWhenListHeadingTypeIsBlank() {
    Map<String, Object> listProperties = new HashMap<>();
    listProperties.put("headingType", "");
    context.create().resource("/content/card/blank-list", listProperties);

    properties.put("headingText", "Test Title");
    resource = context.create().resource("/content/card/blank-list/card", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertEquals("h2", cardStaticDataSource.getTitleElement().getHeadingType());
  }

  @Test
  public void testGetTitleWhenNoHeadingText() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertNull(cardStaticDataSource.getTitleElement());
    assertNull(cardStaticDataSource.getTitle());
  }

  @Test
  public void testGetDescription() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals("Test Description", cardStaticDataSource.getDescription());
  }

  @Test
  public void testGetImageElement() throws AssetCollectionRetrievalException {
    registerAssetRetrievalService();
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    setUpSampleCollection("/content/assets/collection");
    properties.put("imagePath", "/content/assets/collection/asset-1");
    properties.put("imageVariations", new String[]{"variation1", "variation2", "variation3"});
    resource = context.create().resource("/content/card/static/card2", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource.getImageElement());
    assertNotNull(cardStaticDataSource.getImage());
    assertEquals(3, cardStaticDataSource.getImageElement().getVariations().size());
  }

  @Test
  public void testGetImageElementWhenDoesNotExist() throws AssetCollectionRetrievalException {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    properties.put("imagePath", "/content/assets/collection/asset-1");
    properties.put("imageVariations", new String[]{"variation1", "variation2", "variation3"});
    resource = context.create().resource("/content/card/static/card2", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource.getImageElement());
    assertNotNull(cardStaticDataSource.getImage());
  }

  @Test
  public void testGetImageElementWhenNoImage() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNull(cardStaticDataSource.getImageElement());
  }

  @Test
  public void testGetButtonGroupElement() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    properties.put("href", "/content/dam/image.jpg");
    resource = context.create().resource("/content/card/static/card2", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals(1, cardStaticDataSource.getChildren().size());
    assertNotNull(cardStaticDataSource.getButtonGroupElement());
  }

  @Test
  public void testGetButtonGroupElementWhenNoButtons() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNull(cardStaticDataSource.getButtonGroupElement());
  }

  @Test
  public void testGetButtonGroupElementWhenTitleIsStoredAsChild() {
    context.request().setResource(createCardWithButton("/content/card/static/card-title-child"));
    context.create().resource("/content/card/static/card-title-child/titleElement",
            "sling:resourceType", KestrosHeading.RESOURCE_TYPE,
            "headingText", "Stored Title", "headingType", "h5");
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertEquals("Stored Title", cardStaticDataSource.getTitleElement().getHeadingText());
    assertOnlyTheCardsOwnButton();
  }

  @Test
  public void testGetButtonGroupElementWhenChildHasLinkButIsNotAButton() {
    context.request().setResource(createCardWithButton("/content/card/static/card-image-child"));
    context.create().resource("/content/card/static/card-image-child/imageElement",
            "sling:resourceType", KestrosImage.RESOURCE_TYPE, "href", "/content/image-link");
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertOnlyTheCardsOwnButton();
  }

  @Test
  public void testGetButtonGroupElementWhenHeadingIsStoredAsChild() {
    context.request().setResource(createCardWithButton("/content/card/static/card-heading-child"));
    context.create().resource("/content/card/static/card-heading-child/heading",
            "sling:resourceType", KestrosHeading.RESOURCE_TYPE,
            "headingText", "Stored Heading", "headingType", "h5");
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertOnlyTheCardsOwnButton();
  }

  @Test
  public void testGetButtonGroupElementWhenTextIsStoredAsChild() {
    context.request().setResource(createCardWithButton("/content/card/static/card-text-child"));
    context.create().resource("/content/card/static/card-text-child/richtext",
            "sling:resourceType", KestrosRichText.RESOURCE_TYPE, "text", "<p>Stored text</p>");
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertOnlyTheCardsOwnButton();
  }

  // The card's layout prints the stored button. A button group would print it a second time.
  @Test
  public void testGetButtonGroupElementWhenTitleAndButtonAreStoredAndCardHasNoLink() {
    resource = context.create().resource("/content/card/static/card-title-button", properties);
    context.request().setResource(resource);
    createTitleAndButton("/content/card/static/card-title-button");
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertEquals("Stored Title", cardStaticDataSource.getTitleElement().getHeadingText());
    assertNull(cardStaticDataSource.getButtonGroupElement());
  }

  @Test
  public void testGetButtonGroupElementWhenTitleAndButtonAreStoredAndCardHasLink() {
    context.request().setResource(createCardWithButton("/content/card/static/card-all"));
    createTitleAndButton("/content/card/static/card-all");
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertOnlyTheCardsOwnButton();
  }

  @Test
  public void testGetButtonGroupElementWhenButtonsAreStoredOnCard() {
    context.request().setResource(createCardWithButton("/content/card/static/card-buttons"));
    context.create().resource("/content/card/static/card-buttons/first",
            "sling:resourceType", KestrosButton.RESOURCE_TYPE, "text", "First", "href", "/first");
    context.create().resource("/content/card/static/card-buttons/second",
            "sling:resourceType", "kestros/commons/components/content/button",
            "text", "Second", "href", "/second");
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    List<KestrosButton> buttons = cardStaticDataSource.getButtonGroupElement().getButtonsElements();
    assertEquals(3, buttons.size());
    assertEquals("First", buttons.get(0).getText());
    assertEquals("Second", buttons.get(1).getText());
    assertEquals("Read more", buttons.get(2).getText());
  }

  @Test
  public void testGetButtonGroupElementWhenButtonGroupIsStored() {
    context.request().setResource(createCardWithButton("/content/card/static/card-group"));
    context.create().resource("/content/card/static/card-group/buttonGroupElement");
    context.create().resource("/content/card/static/card-group/buttonGroupElement/button",
            "text", "Grouped", "href", "/grouped");
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    List<KestrosButton> buttons = cardStaticDataSource.getButtonGroupElement().getButtonsElements();
    assertEquals(1, buttons.size());
    assertEquals("Grouped", buttons.get(0).getText());
  }

  private Resource createCardWithButton(String path) {
    properties.put("text", "Read more");
    properties.put("href", "/content/site/page");
    return context.create().resource(path, properties);
  }

  private void createTitleAndButton(String cardPath) {
    context.create().resource(cardPath + "/titleElement",
            "sling:resourceType", KestrosHeading.RESOURCE_TYPE,
            "headingText", "Stored Title", "headingType", "h4");
    context.create().resource(cardPath + "/button",
            "sling:resourceType", KestrosButton.RESOURCE_TYPE,
            "text", "Stored Button", "href", "/stored");
  }

  private void assertOnlyTheCardsOwnButton() {
    assertNotNull(cardStaticDataSource.getButtonGroupElement());
    List<KestrosButton> buttons = cardStaticDataSource.getButtonGroupElement().getButtonsElements();
    assertEquals(1, buttons.size());
    assertEquals("Read more", buttons.get(0).getText());
    assertEquals("/content/site/page", buttons.get(0).getHref());
  }

  @Test
  public void testGetChildren() throws AssetCollectionRetrievalException {
    registerAssetRetrievalService();
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    setUpSampleCollection("/content/assets/collection");
    properties.put("href", "/content/dam/image.jpg");
    properties.put("imagePath", "/content/assets/collection/asset-1");
    resource = context.create().resource("/content/card/static/card2", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals(2, cardStaticDataSource.getChildren().size());
  }

  @Test
  public void testGetChildrenWhenNoChildren() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals(0, cardStaticDataSource.getChildren().size());
  }

  @Test
  public void testGetId() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals("id", cardStaticDataSource.getId());
  }

  @Test
  public void testIsSynthetic() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertFalse(cardStaticDataSource.isSynthetic());
  }

  @Test
  public void testGetResource() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource.getResource());
    assertEquals("/content/card/static/card", cardStaticDataSource.getResource().getPath());
  }

  @Test
  public void testGetResourceResolver() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource.getResourceResolver());
  }

  @Test
  public void testGetParentPath() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals("/content/card/static", cardStaticDataSource.getParentPath());
  }

  @Test
  public void testGetVariations() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals(3, cardStaticDataSource.getVariations().size());
  }

  @Test
  public void testGetLayout() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource.getLayout());
    assertEquals("default", cardStaticDataSource.getLayout());
  }

  @Test
  public void testGetForcedResourceName() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals("card", cardStaticDataSource.getForcedResourceName());
  }

  @Test
  public void testGetUiFramework() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource.getUiFramework());
  }

  @Test
  public void testTestGetLayout() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource.getLayout());
  }

  @Test
  public void testGetAppliedVariations() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals(3, cardStaticDataSource.getVariations().size());
  }

  @Test
  public void testGetInlineVariations() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals("", cardStaticDataSource.getInlineVariations());
  }

  @Test
  public void testGetPath() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals("/content/card/static/card", cardStaticDataSource.getPath());
  }


  @Test
  public void testIsDataSourceComponent() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertTrue(cardStaticDataSource.isDataSourceComponent());
  }

  @Test
  public void testGetRequestAttributes() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource.getRequestAttributes());
  }
}