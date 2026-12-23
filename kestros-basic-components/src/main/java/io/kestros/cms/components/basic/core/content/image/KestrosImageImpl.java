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

package io.kestros.cms.components.basic.core.content.image;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.kestros.cms.assets.api.exceptions.AssetRetrievalException;
import io.kestros.cms.assets.api.models.Asset;
import io.kestros.cms.assets.api.services.AssetRetrievalService;
import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.BaseSyntheticResource;
import io.kestros.cms.components.basic.core.LinkUtils;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;

/**
 * Implementation of the image element.
 */
public class KestrosImageImpl extends BaseSyntheticResource implements KestrosImage {
  @OSGiService
  private ComponentVariationRetrievalService componentVariationRetrievalService;
  @OSGiService
  private ComponentUiFrameworkViewRetrievalService componentUiFrameworkViewRetrievalService;

  private String imagePath;
  private String altText;
  private String caption;
  private String imageTitle;
  private String href;
  private String ariaLabel;
  private String anchorTitle;
  private AnchorTarget target;
  private AssetRetrievalService assetRetrievalService;

  /**
   * Builds an image from the values it is given.
   *
   * @param imagePath Path to the image asset.
   * @param altText Alternative text for the image.
   * @param caption Caption rendered beneath the image.
   * @param imageTitle Title shown for the image.
   * @param href Destination the image links to.
   * @param ariaLabel ARIA label for the image link.
   * @param anchorTitle Title attribute for the image link.
   * @param target Target attribute for the image link.
   * @param dataSource Datasource the element is built by.
   * @param resourcePrefix Prefix for the path of the synthetic resource.
   * @param forcedResourceName Name to force on the synthetic resource.
   * @param assetRetrievalService Service the image asset is looked up through.
   * @throws ComponentConfigurationException The element could not be configured.
   */
  @SuppressFBWarnings(value = "WEM_WEAK_EXCEPTION_MESSAGING",
      justification = "Message kept word for word from the base branch: adding context changes "
          + "wording people see, which a cleanup card does not do (D-CMS-040). Follow-up #2589.")
  public KestrosImageImpl(String imagePath,
          String altText, String caption,
          String imageTitle,
          String href, String ariaLabel,
          String anchorTitle, @Nullable AnchorTarget target,
          @Nonnull BaseSlingModelDataSource dataSource,
          String resourcePrefix,
          String forcedResourceName, AssetRetrievalService assetRetrievalService) throws
          ComponentConfigurationException {
    super(dataSource, resourcePrefix,
            forcedResourceName);
    this.assetRetrievalService = assetRetrievalService;
    this.imagePath = imagePath;
    this.altText = altText;
    this.caption = caption;
    this.imageTitle = imageTitle;
    this.href = href;
    this.ariaLabel = ariaLabel;
    this.anchorTitle = anchorTitle;
    this.target = target != null ? target : AnchorTarget.SAME_WINDOW;
    if (StringUtils.isEmpty(this.imagePath)) {
      throw new ComponentConfigurationException("Missing required property");
    }
  }

  /**
   * Builds an image from the properties of the given resource.
   *
   * @param resource Resource the image properties are read from.
   * @param dataSource Datasource the element is built by.
   * @param resourcePrefix Prefix for the path of the synthetic resource.
   * @param forcedResourceName Name to force on the synthetic resource.
   * @param assetRetrievalService Service the image asset is looked up through.
   * @throws ComponentConfigurationException The element could not be configured.
   */
  @SuppressFBWarnings(value = "WEM_WEAK_EXCEPTION_MESSAGING",
      justification = "Message kept word for word from the base branch: adding context changes "
          + "wording people see, which a cleanup card does not do (D-CMS-040). Follow-up #2589.")
  public KestrosImageImpl(Resource resource,
          @Nonnull BaseSlingModelDataSource dataSource,
          String resourcePrefix,
          String forcedResourceName, AssetRetrievalService assetRetrievalService) throws
          ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.assetRetrievalService = assetRetrievalService;
    String assetPath = resource.getValueMap().get("imagePath", String.class);
    if (assetPath != null && LinkUtils.isLinkExternal(assetPath)) {
      try {
        Asset asset = getAsset(assetPath, resource.getResourceResolver());
        this.imagePath = asset.getPath();
      } catch (AssetRetrievalException e) {
        throw new ComponentConfigurationException("Could not retrieve asset for path: " + assetPath,
                e);
      }
    } else {
      this.imagePath = assetPath;
    }

    this.altText = resource.getValueMap().get("altText", String.class);
    this.caption = resource.getValueMap().get("caption", String.class);
    this.imageTitle = resource.getValueMap().get("imageTitle", String.class);
    this.href = resource.getValueMap().get("href", String.class);
    this.ariaLabel = resource.getValueMap().get("ariaLabel", String.class);
    this.anchorTitle = resource.getValueMap().get("anchorTitle", String.class);
    this.target = AnchorTarget.lookup(resource);
    if (StringUtils.isEmpty(this.imagePath)) {
      throw new ComponentConfigurationException("Missing required property");
    }
  }

  /**
   * Resolves an asset by path.
   *
   * @param path Path of the asset.
   * @param resourceResolver Resolver to read it with.
   * @return The asset at that path.
   * @throws AssetRetrievalException No AssetRetrievalService is available, or the asset cannot be
   *         retrieved.
   */
  @Nonnull
  @SuppressFBWarnings(value = "WEM_WEAK_EXCEPTION_MESSAGING",
      justification = "Message kept word for word from the base branch: adding context changes "
          + "wording people see, which a cleanup card does not do (D-CMS-040). Follow-up #2589.")
  final Asset getAsset(@Nonnull String path, @Nonnull ResourceResolver resourceResolver)
          throws AssetRetrievalException {
    if (assetRetrievalService == null) {
      throw new AssetRetrievalException("AssetRetrievalService is not available.");
    }
    return assetRetrievalService.getAsset(path, null, resourceResolver);
  }

  @Nullable
  @Override
  public String getImageTitle() {
    return imageTitle;
  }

  /**
   * Path of the image this element renders.
   *
   * <p>Never null: both constructors throw when it is missing, which is why this can honour the
   * interface's @Nonnull rather than relaxing it.
   *
   * @return Path of the image.
   */
  @Nonnull
  @Override
  public String getImagePath() {
    return imagePath;
  }

  @Nullable
  @Override
  public String getHref() {
    return href;
  }

  @Nullable
  @Override
  public String getAriaLabel() {
    return ariaLabel;
  }

  @Nullable
  @Override
  public String getAnchorTitle() {
    return anchorTitle;
  }

  @Nullable
  @Override
  public String getRel() {
    return "";
  }

  @Nullable
  @Override
  public String getAriaDescribedBy() {
    return "";
  }

  @Nullable
  @Override
  public String getLang() {
    return "";
  }

  @Nonnull
  @Override
  public AnchorTarget getTarget() {
    return target;
  }


  @Nullable
  @Override
  public String getCaption() {
    return caption;
  }

  @Nonnull
  @Override
  public String getAltText() {
    return altText;
  }

  @JsonIgnore
  @Nonnull
  @Override
  public ComponentVariationRetrievalService getComponentVariationRetrievalService() {
    return componentVariationRetrievalService;
  }

  @JsonIgnore
  @Nonnull
  @Override
  public ComponentUiFrameworkViewRetrievalService getComponentUiFrameworkViewRetrievalService() {
    return componentUiFrameworkViewRetrievalService;
  }
}
