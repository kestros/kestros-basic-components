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

package io.kestros.cms.components.basic.core.content.card;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.kestros.cms.assets.api.exceptions.AssetRetrievalException;
import io.kestros.cms.assets.api.models.Asset;
import io.kestros.cms.assets.api.services.AssetRetrievalService;
import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.LinkUtils;
import io.kestros.cms.components.basic.core.LogUtils;
import io.kestros.cms.components.basic.core.content.button.KestrosButtonImpl;
import io.kestros.cms.components.basic.core.content.buttongroup.KestrosButtonGroupImpl;
import io.kestros.cms.components.basic.core.content.heading.KestrosHeadingImpl;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import io.kestros.cms.sitebuilding.api.models.BaseContentPage;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementation of the card element.
 */
@SuppressFBWarnings(value = "SPP_FIELD_COULD_BE_STATIC",
        justification = "Raised for the fields imagePath and layout, which are never assigned or "
                + "read. Clearing it means deleting them, which a cleanup card does not do "
                + "(D-CMS-040); fb-contrib reports it per class, so it cannot sit on the fields. "
                + "Removal is filed as a follow-up.")
public class KestrosCardImpl extends BaseContainerSyntheticResource implements KestrosCard {

  private static final Logger LOG = LoggerFactory.getLogger(KestrosCardImpl.class);

  private KestrosHeading title;
  private String description;
  private String imagePath;
  private String layout;
  private KestrosImage image;
  private KestrosButtonGroup buttonGroup;
  /**
   * Set from the constructor, never injected: this class is not a Sling Model and is only ever
   * built with {@code new}. It previously carried {@code @OSGiService @Optional}, which looked like
   * injection and did nothing - the exact confusion this card was opened to remove.
   */
  @Nullable
  private AssetRetrievalService assetRetrievalService;

  /**
   * Builds a card describing the given page.
   *
   * @param page Page the card describes.
   * @param buttonText Text shown on the card's button.
   * @param dataSource Datasource the element is built by.
   * @param resourcePrefix Prefix for the path of the synthetic resource.
   * @param forcedResourceName Name to force on the synthetic resource.
   * @throws ComponentConfigurationException The element could not be configured.
   */
  public KestrosCardImpl(BaseContentPage page, @Nullable String buttonText,
          @Nonnull BaseSlingModelDataSource dataSource,
          @Nonnull String resourcePrefix,
          @Nullable String forcedResourceName) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    configureFromPage(page, buttonText, dataSource, forcedResourceName, null);
  }

  /**
   * Builds a card from a page, resolving the page's image against the asset repository so the card
   * can show the asset's own title and description.
   *
   * <p>Callers that have an {@link AssetRetrievalService} should use this constructor. The
   * five-argument one builds the same card with a null service, which is why cards built by
   * callers without one lose the asset's title and description.
   *
   * @param page Page to build the card from.
   * @param buttonText Text for the card's button, or null for no button.
   * @param dataSource Data source the card belongs to.
   * @param resourcePrefix Resource prefix.
   * @param forcedResourceName Forced resource name, or null.
   * @param assetRetrievalService Service used to look up the image's asset. Null is tolerated: the
   *         image still renders, without the asset's title or description.
   * @throws ComponentConfigurationException Card could not be configured.
   */
  public KestrosCardImpl(BaseContentPage page, @Nullable String buttonText,
          @Nonnull BaseSlingModelDataSource dataSource,
          @Nonnull String resourcePrefix,
          @Nullable String forcedResourceName,
          @Nullable AssetRetrievalService assetRetrievalService)
          throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    configureFromPage(page, buttonText, dataSource, forcedResourceName, assetRetrievalService);
  }

  /**
   * Builds the card's elements from a page. Both constructors call this rather than one delegating
   * to the other, so the six-argument constructor's only callers are the data sources that use it.
   *
   * @param page Page to build the card from.
   * @param buttonText Text for the card's button, or null for no button.
   * @param dataSource Data source the card belongs to.
   * @param forcedResourceName Forced resource name, or null.
   * @param assetRetrievalService Service used to look up the image's asset, or null.
   */
  private void configureFromPage(final BaseContentPage page, @Nullable final String buttonText,
          @Nonnull final BaseSlingModelDataSource dataSource,
          @Nullable final String forcedResourceName,
          @Nullable final AssetRetrievalService assetRetrievalService) {
    this.assetRetrievalService = assetRetrievalService;

    this.description = page.getDisplayDescription();
    try {
      // The level comes from the list. A card built from a page has no resource of its own to
      // carry an override, so hardcoding it here made the list's authored Heading Level do nothing
      // on Child Pages and Tag Search.
      this.title = new KestrosHeadingImpl(page.getDisplayTitle(),
              CardHeadingType.resolveFromList(dataSource.getResource()),
              dataSource, "title", "titleElement");
    } catch (final ComponentConfigurationException e) {
      this.title = null;
    }
    final AssetText assetText = readAssetTextForPage(page);
    try {
      this.image = new KestrosImageImpl(page.getImagePath(),
              assetText.title,
              assetText.description,
              assetText.title,
              null, null, null, AnchorTarget.SAME_WINDOW,
              dataSource,
              "image",
              "imageElement", this.assetRetrievalService);
    } catch (final ComponentConfigurationException e) {
      this.image = null;
    }
    try {
      if (StringUtils.isNotBlank(buttonText)) {
        List<KestrosButton> buttons = Collections.singletonList(
                new KestrosButtonImpl(buttonText, LinkUtils.getLink(page.getPath()), null,
                        AnchorTarget.SAME_WINDOW, null, null, null, null, false,
                        dataSource,
                        "button", forcedResourceName));
        this.buttonGroup = new KestrosButtonGroupImpl(buttons,
                dataSource,
                "buttonGroup", "buttonGroupElement");
      } else {
        this.buttonGroup = null;
      }
    } catch (final ComponentConfigurationException e) {
      this.buttonGroup = null;
    }
  }

  /**
   * The asset's title and description, already read. Reading them is part of resolving the asset:
   * an asset that resolves but whose properties cannot be read is just as unreadable as one that
   * does not resolve, and the caller must not have to guard the getters separately.
   */
  static final class AssetText {
    final String title;
    final String description;

    AssetText(@Nullable final String title, @Nullable final String description) {
      this.title = title;
      this.description = description;
    }
  }

  /**
   * Resolves the page's image asset AND reads its title and description, with every call against
   * the asset inside the same guard.
   *
   * <p>The properties are read here rather than by the caller deliberately. When they were read at
   * the call site, an asset that resolved but threw from {@code getTitle()} escaped the
   * constructor, and {@code CardListChildPagesDataSource} turns anything escaping into a
   * RuntimeException that
   * loses the whole card list. One unreadable asset blanked the page.
   *
   * @param page Page the card is built from.
   * @return The asset's title and description, both null when there is no service, no image
   *         path, or the asset cannot be resolved or read.
   */
  @Nonnull
  final AssetText readAssetTextForPage(@Nonnull final BaseContentPage page) {
    final Asset asset = getAssetForPage(page);
    if (asset == null) {
      return new AssetText(null, null);
    }
    try {
      return new AssetText(asset.getTitle(), asset.getDescription());
    } catch (final RuntimeException e) {
      LOG.warn("Resolved the asset for card image on {} but could not read its properties. {}: {} "
              + "The image renders without the asset's title or description.",
              LogUtils.forLog(page.getPath()), e.getClass().getSimpleName(),
              LogUtils.forLog(e.getMessage()));
      return new AssetText(null, null);
    }
  }

  /**
   * Resolves the asset behind a page's image, so the card can carry the asset's own title and
   * description.
   *
   * <p>A card whose asset cannot be resolved still renders its image - it simply loses the title
   * and description - and the failure is logged rather than swallowed. Danny, 2026-08-04: dropping
   * the card would surprise an author more than a missing caption, and silence is what hid this
   * for months.
   *
   * @param page Page the card is built from.
   * @return The page image's asset, or null when there is no service, no image path, or the asset
   *         cannot be resolved.
   */
  @Nullable
  final Asset getAssetForPage(@Nonnull final BaseContentPage page) {
    final String imagePath = page.getImagePath();
    if (StringUtils.isBlank(imagePath)) {
      return null;
    }
    final String safePath = LogUtils.forLog(page.getPath());
    if (assetRetrievalService == null) {
      LOG.warn("Unable to resolve the asset for card image on {}. No AssetRetrievalService "
              + "available; the image renders without the asset's title or description.",
              safePath);
      return null;
    }
    try {
      return assetRetrievalService.getAsset(imagePath, null, page.getResourceResolver());
    } catch (final AssetRetrievalException e) {
      LOG.warn("Unable to resolve asset {} for card image on {}. {} The image renders without the "
              + "asset's title or description.", LogUtils.forLog(imagePath), safePath,
              LogUtils.forLog(e.getMessage()));
      return null;
    } catch (final RuntimeException e) {
      // A card that cannot resolve its asset must still render. CardListChildPagesDataSource used
      // to wrap anything escaping this constructor in a RuntimeException, which lost the WHOLE card
      // list - so one unreadable asset would blank the page rather than drop one caption.
      LOG.warn("Unexpected failure resolving asset {} for card image on {}. {}: {} The image "
              + "renders without the asset's title or description.", LogUtils.forLog(imagePath),
              safePath, e.getClass().getSimpleName(), LogUtils.forLog(e.getMessage()));
      return null;
    }
  }


  /**
   * Builds a card from the elements it is given.
   *
   * @param description Description shown on the card.
   * @param title Heading shown on the card.
   * @param image Image shown on the card.
   * @param buttonGroup Buttons shown on the card.
   * @param dataSource Datasource the element is built by.
   * @param resourcePrefix Prefix for the path of the synthetic resource.
   * @param forcedResourceName Name to force on the synthetic resource.
   * @throws ComponentConfigurationException The element could not be configured.
   */
  public KestrosCardImpl(String description, KestrosHeading title, KestrosImage image,
          KestrosButtonGroup buttonGroup,
          @Nonnull BaseSlingModelDataSource dataSource, String resourcePrefix,
          @Nullable String forcedResourceName)
          throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.title = title;
    this.description = description;
    this.image = image;
    this.buttonGroup = buttonGroup;
  }

  @Nullable
  @Override
  public KestrosHeading getTitleElement() {
    return title;
  }

  @Nullable
  @Override
  public String getDescription() {
    return description;
  }

  @Nullable
  @Override
  public KestrosImage getImageElement() {
    return image;
  }

  @Nullable
  @Override
  public KestrosButtonGroup getButtonGroupElement() {
    return buttonGroup;
  }

}
