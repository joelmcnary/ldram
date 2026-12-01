/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.common.ldraw.file.extensions;

import java.util.Locale;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.LDrawLineType;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(callSuper = true)
public class ColourMetaLine extends Comment {

	private String colorName;
	private int code;
	private String valueHex;
	private String edgeSpec;
	private Integer alpha;
	private Integer luminance;
	private String finishType;
	private String materialSpec;

	public ColourMetaLine(String rawComment, String[] tokens) {
		this.setLineType(LDrawLineType.COMMENT);
		this.setComment(rawComment);
		parseTokens(tokens);
	}

	private ColourMetaLine() {
		this.setLineType(LDrawLineType.COMMENT);
	}

	private void parseTokens(String[] tokens) {
		if (tokens.length < 2) {
			return;
		}
		this.colorName = tokens[1];
		int i = 2;
		while (i < tokens.length) {
			String key = tokens[i].toUpperCase(Locale.ROOT);
			switch (key) {
			case "CODE":
				if (i + 1 < tokens.length) {
					this.code = Integer.parseInt(tokens[++i]);
				}
				break;
			case "VALUE":
				if (i + 1 < tokens.length) {
					this.valueHex = tokens[++i];
				}
				break;
			case "EDGE":
				if (i + 1 < tokens.length) {
					this.edgeSpec = tokens[++i];
				}
				break;
			case "ALPHA":
				if (i + 1 < tokens.length) {
					this.alpha = Integer.valueOf(Integer.parseInt(tokens[++i]));
				}
				break;
			case "LUMINANCE":
				if (i + 1 < tokens.length) {
					this.luminance = Integer.valueOf(Integer.parseInt(tokens[++i]));
				}
				break;
			case "CHROME":
			case "PEARLESCENT":
			case "RUBBER":
			case "MATTE_METALLIC":
			case "METAL":
				this.finishType = key;
				break;
			case "MATERIAL":
				StringBuilder mat = new StringBuilder();
				for (int j = i + 1; j < tokens.length; j++) {
					if (mat.length() > 0) {
						mat.append(' ');
					}
					mat.append(tokens[j]);
				}
				this.materialSpec = mat.toString();
				if (this.finishType == null && tokens.length > i + 1) {
					this.finishType = "MATERIAL_" + tokens[i + 1].toUpperCase(Locale.ROOT);
				}
				i = tokens.length;
				break;
			default:
				break;
			}
			i++;
		}
	}

	@Override
	public ColourMetaLine createCopy() {
		ColourMetaLine copy = new ColourMetaLine();
		super.fillCopy(copy);
		copy.colorName = this.colorName;
		copy.code = this.code;
		copy.valueHex = this.valueHex;
		copy.edgeSpec = this.edgeSpec;
		copy.alpha = this.alpha;
		copy.luminance = this.luminance;
		copy.finishType = this.finishType;
		copy.materialSpec = this.materialSpec;
		return copy;
	}

}
