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

package io.kestros.cms.components.basic.core.content.videoembed;

import io.kestros.cms.components.basic.api.content.KestrosVideoEmbed;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

/**
 * Datasource that turns a configured YouTube video id or URL into an embed iframe.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class VideoEmbedYouTubeDataSource extends BaseSlingModelDataSource
        implements KestrosVideoEmbed {

  private static final Pattern YOUTUBE_VIDEO_ID =
          Pattern.compile("^[a-zA-Z0-9_-]{11}$");

  private static final Pattern YOUTUBE_URL_ID =
          Pattern.compile(
                  "(?:youtu\\.be/|youtube\\.com/(?:watch\\?v=|embed/))([a-zA-Z0-9_-]{11})"
          );

  // very conservative: any angle brackets = HTML
  private static final Pattern HTML_PATTERN =
          Pattern.compile("[<>]");

  boolean isValidVideoInput(@Nullable String input) {
    if (input == null) {
      return false;
    }

    String value = input.trim();

    // Reject anything that looks like HTML.
    if (HTML_PATTERN.matcher(value).find()) {
      return false;
    }

    // A raw video ID.
    if (YOUTUBE_VIDEO_ID.matcher(value).matches()) {
      return true;
    }

    // A known YouTube URL format.
    Matcher matcher = YOUTUBE_URL_ID.matcher(value);
    return matcher.find();
  }


  @Nullable
  @Override
  public String getVideoEmbedCode() {
    if (!isValidVideoInput(getYoutubeVideo())) {
      return null;
    }

    String videoId = extractVideoId(getYoutubeVideo());
    if (StringUtils.isBlank(videoId)) {
      return null;
    }

    String src = buildEmbedUrl(videoId);
    if (StringUtils.isBlank(src)) {
      return null;
    }

    return String.format(
            "<iframe src=\"%s\" "
                    + "        style=\"width:100%%;height:100%%;border:0;\" "
                    + "        %s "
                    + "        allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; "
                    + "gyroscope; "
                    + "picture-in-picture; fullscreen\" "
                    + "        referrerpolicy=\"strict-origin-when-cross-origin\">"
                    + "</iframe>",
            src,
            isAllowFullscreen() ? "allowfullscreen" : ""
    );
  }

  @Nullable
  private String getYoutubeVideo() {
    return getResource().getValueMap().get("youtubeVideo", String.class);
  }

  private boolean isMute() {
    return getResource().getValueMap().get("mute", Boolean.FALSE);
  }

  private boolean isAllowFullscreen() {
    return getResource().getValueMap().get("allowFullScreen", Boolean.TRUE);
  }

  @Nonnull
  private String buildEmbedUrl(@Nonnull String videoId) {
    String base = "https://www.youtube.com/embed/";
    List<String> params = new ArrayList<>(1);

    if (isMute()) {
      params.add("mute=1");
    }

    return base + videoId + (params.isEmpty() ? "" : "?" + String.join("&", params));
  }

  /**
   * Pulls the eleven-character video id out of whatever the author typed.
   *
   * @param value Raw id, share link or watch URL.
   * @return The video id, or null when the value is blank or carries no id.
   */
  @Nullable
  private String extractVideoId(@Nullable String value) {
    if (StringUtils.isBlank(value)) {
      return null;
    }

    if (!value.contains("youtube") && !value.contains("youtu.be")) {
      return value;
    }

    if (value.contains("youtu.be/")) {
      return value.substring(value.lastIndexOf('/') + 1);
    }

    int index = value.indexOf("v=");
    if (index != -1) {
      return value.substring(index + 2).split("&")[0];
    }

    return null;
  }

}
