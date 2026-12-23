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

package io.kestros.cms.components.basic.core.content.video;

import io.kestros.cms.assets.api.exceptions.AssetRetrievalException;
import io.kestros.cms.assets.api.models.Asset;
import io.kestros.cms.assets.api.services.AssetRetrievalService;
import io.kestros.cms.components.basic.api.content.KestrosVideo;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;

/**
 * Datasource that builds a video from the resource it is adapted from.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class VideoStaticDataSource extends BaseSlingModelDataSource implements KestrosVideo {
  @OSGiService
  @Optional
  private AssetRetrievalService assetRetrievalService;

  /**
   * Path the video is served from.
   *
   * <p>Guarded on the asset. With no AssetRetrievalService bound, getVideoAsset() returns null
   * and this used to dereference it, so a video component on an instance without the asset
   * service threw instead of falling back to its fallback text.
   *
   * @return Path of the video asset, or null when it cannot be resolved.
   */
  @Nullable
  @Override
  public String getVideoSource() {
    try {
      final Asset videoAsset = getVideoAsset();
      if (videoAsset == null) {
        return null;
      }
      return videoAsset.getPath();
    } catch (AssetRetrievalException e) {
      return null;
    }
  }

  @Nonnull
  @Override
  public String getFallbackText() {
    return getResource().getValueMap().get("fallbackText", StringUtils.EMPTY);
  }

  @Nullable
  String getVideoPath() {
    return getResource().getValueMap().get("videoPath", String.class);
  }

  @Nullable
  Asset getVideoAsset() throws AssetRetrievalException {
    if (assetRetrievalService != null) {
      return assetRetrievalService.getAsset(getVideoPath(), null, getResourceResolver());
    }
    return null;
  }
}
