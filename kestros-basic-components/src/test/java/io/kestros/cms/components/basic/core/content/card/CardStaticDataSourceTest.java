package io.kestros.cms.components.basic.core.content.card;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.kestros.cms.assets.api.exceptions.AssetCollectionRetrievalException;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosRichText;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import io.kestros.cms.uiframeworks.api.exceptions.InvalidThemeException;
import io.kestros.cms.uiframeworks.api.exceptions.ThemeRetrievalException;
import io.kestros.cms.uiframeworks.api.exceptions.UiFrameworkRetrievalException;
import io.kestros.commons.structuredslingmodels.exceptions.ResourceNotFoundException;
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
    properties.put("text", "Button");
    resource = context.create().resource("/content/card/static/card2", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);
    assertEquals(1, cardStaticDataSource.getChildren().size());
    assertNotNull(cardStaticDataSource.getButtonGroupElement());
  }

  /** A button with no text would print an empty link. */
  @Test
  public void testGetButtonGroupElementWhenThereIsALinkButNoButtonText() {
    properties.put("href", "/content/page");
    resource = context.create().resource("/content/card/static/card-no-text", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertNull(cardStaticDataSource.getButtonGroupElement());
    assertNull(cardStaticDataSource.getButtonGroup());
    assertEquals(0, cardStaticDataSource.getChildren().size());
  }

  @Test
  public void testGetButtonGroupElementWhenTheButtonTextIsBlank() {
    properties.put("href", "/content/page");
    properties.put("text", " ");
    resource = context.create().resource("/content/card/static/card-blank-text", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertNull(cardStaticDataSource.getButtonGroupElement());
  }

  @Test
  public void testGetButtonGroupElementKeepsTheTextAndLinkOfTheCard() {
    properties.put("href", "/content/page");
    properties.put("text", "Read more");
    resource = context.create().resource("/content/card/static/card-text", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    final KestrosButtonGroup buttonGroup = cardStaticDataSource.getButtonGroupElement();
    assertNotNull(buttonGroup);
    assertEquals(1, buttonGroup.getButtonsElements().size());
    assertEquals("Read more", buttonGroup.getButtonsElements().get(0).getText());
    assertEquals("/content/page", buttonGroup.getButtonsElements().get(0).getHref());
  }

  /** Buttons stored in the card's own Button Group stay as they were authored. */
  @Test
  public void testGetButtonGroupElementKeepsAStoredButtonGroup() {
    resource = context.create().resource("/content/card/static/card-stored-group", properties);
    context.create().resource("/content/card/static/card-stored-group/buttonGroupElement/first",
        "href", "/content/page");
    context.create().resource("/content/card/static/card-stored-group/buttonGroupElement/second",
        "href", "/content/other", "text", "Second");
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertNotNull(cardStaticDataSource.getButtonGroupElement());
    assertEquals(2, cardStaticDataSource.getButtonGroupElement().getButtonsElements().size());
  }

  @Test
  public void testGetButtonGroupElementWhenNoStoredButtonHasText() {
    resource = context.create().resource("/content/card/static/card-stored-no-text", properties);
    context.create().resource("/content/card/static/card-stored-no-text/buttonGroupElement/first",
        "href", "/content/page");
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertNull(cardStaticDataSource.getButtonGroupElement());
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
    properties.put("text", "Button");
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
  public void testGetUiFramework() throws ResourceNotFoundException, InvalidThemeException,
      ThemeRetrievalException, UiFrameworkRetrievalException {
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

  private CardStaticDataSource cardWithButton(String name, String href) {
    properties.put("text", "Read more");
    properties.put("href", href);
    resource = context.create().resource("/content/card/static/" + name, properties);
    context.request().setResource(resource);
    return context.request().adaptTo(CardStaticDataSource.class);
  }

  /** The Button Link field saves a page's path without its extension. */
  @Test
  public void testGetLinkHrefAddsTheExtensionToAPagePath() {
    cardStaticDataSource = cardWithButton("card-page-button", "/content/sites/site/other");

    assertEquals("/content/sites/site/other.html", cardStaticDataSource.getLinkHref());
    assertEquals("/content/sites/site/other", cardStaticDataSource.getPrimaryButton().getHref());
  }

  @Test
  public void testGetLinkHrefWhenTheCardAlsoHasAPicture() {
    properties.put("text", "Read more");
    properties.put("href", "/content/sites/site/other");
    resource = context.create().resource("/content/card/static/card-picture-button", properties);
    context.create().resource("/content/card/static/card-picture-button/imageElement",
            "src", "/content/dam/image.jpg");
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertEquals("/content/sites/site/other.html", cardStaticDataSource.getLinkHref());
  }

  @Test
  public void testGetLinkHrefWhenTheCardHasAButtonGroup() {
    resource = context.create().resource("/content/card/static/card-button-group", properties);
    context.create().resource("/content/card/static/card-button-group/buttonGroupElement/button",
            "text", "Read more", "href", "/content/sites/site/other");
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertEquals("/content/sites/site/other.html", cardStaticDataSource.getLinkHref());
  }

  @Test
  public void testGetLinkHrefWhenTheButtonHasNoText() {
    properties.put("href", "/content/sites/site/other");
    resource = context.create().resource("/content/card/static/card-no-button-text", properties);
    context.request().setResource(resource);
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertNull(cardStaticDataSource.getLinkHref());
  }

  @Test
  public void testGetLinkHrefKeepsAnExternalLink() {
    assertEquals("https://example.com/page",
            cardWithButton("card-external-button", "https://example.com/page").getLinkHref());
  }

  @Test
  public void testGetLinkHrefWhenTheButtonHasAnEmptyLink() {
    assertNull(cardWithButton("card-empty-button-link", "").getLinkHref());
  }

  @Test
  public void testGetLinkHrefWhenTheCardLeadsNowhere() {
    cardStaticDataSource = context.request().adaptTo(CardStaticDataSource.class);

    assertNull(cardStaticDataSource.getLinkHref());
  }
}
