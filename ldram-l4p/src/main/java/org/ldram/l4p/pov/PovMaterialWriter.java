/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.pov;

import java.io.IOException;
import java.io.Writer;

import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.color.ColorFinish;
import org.ldram.l4p.color.ColorRegistry;
import org.ldram.l4p.color.LDrawColor;
import org.ldram.l4p.geometry.SeamCalculator;
import org.ldram.l4p.model.LoadedScene;

public final class PovMaterialWriter {

	private static final String NL = "\n";

	private PovMaterialWriter() {
	}

	public static String colorIdSuffix(int colorCode) {
		if (colorCode >= 0x02000000) {
			return String.format("0x%08X", colorCode);
		}
		return Integer.toString(colorCode);
	}

	public static String materialName(int colorCode) {
		return "L3Color" + colorIdSuffix(colorCode);
	}

	public static String textureName(int colorCode) {
		return "L3Texture" + colorIdSuffix(colorCode);
	}

	public static void writeDefines(L4PConfig config, Writer out) throws IOException {
		out.write("//// Defines" + NL + NL);
		out.write("#declare L3Version = 1.4;" + NL + NL);
		out.write("#declare L3Quality = " + config.getQuality()
				+ ";  // Quality level, 0=BBox, 1=no refr, 2=normal, 3=studlogo, 4=stud2logo" + NL + NL);
		out.write("#declare L3SW = " + SeamCalculator.formatNum(config.getSeamWidth())
				+ ";  // Width of seam between two bricks" + NL + NL);
		out.write("#declare L3Studs = " + (config.isStudsEnabled() ? "1" : "0") + ";  // 1=on 0=off" + NL + NL);
		out.write("#declare L3Bumps = " + (config.isBumpsEnabled() ? "1" : "0") + ";  // 1=on 0=off" + NL + NL + NL);
		out.write("#declare L3Ambient = 0.4;" + NL);
		out.write("#declare L3Diffuse = 0.4;" + NL);
		out.write("#declare L3Ior     = 1.25;" + NL);
		out.write("#declare L3NormalBumps = normal { bumps 0.01 scale 20 }" + NL);
		out.write("#declare L3NormalSlope = normal { bumps 0.3 scale 0.5 }" + NL + NL + NL);
		out.write("#declare L3SWT = (L3SW ? L3SW : 0.001);  // At least a small seam when transparent" + NL + NL);
		writeStudLogo(out);
		out.write(NL + NL);
	}

	private static void writeStudLogo(Writer out) throws IOException {
		out.write("#declare L3Logo = union {" + NL);
		out.write("\tsphere {<-59,0,-96>,6}" + NL);
		out.write("\tcylinder {<-59,0,-96>,<59,0,-122>,6 open}" + NL);
		out.write("\tsphere {<59,0,-122>,6}" + NL);
		out.write("\tcylinder {<59,0,-122>,<59,0,-84>,6 open}" + NL);
		out.write("\tsphere {<59,0,-84>,6}" + NL + NL);
		out.write("\tsphere {<-59,0,-36>,6}" + NL);
		out.write("\tcylinder {<-59,0,-36>,<-59,0,1>,6 open}" + NL);
		out.write("\tsphere {<-59,0,1>,6}" + NL);
		out.write("\tcylinder {<0,0,-49>,<0,0,-25>,6 open}" + NL);
		out.write("\tsphere {<0,0,-25>,6}" + NL);
		out.write("\tsphere {<59,0,-62>,6}" + NL);
		out.write("\tcylinder {<59,0,-62>,<59,0,-24>,6 open}" + NL);
		out.write("\tsphere {<59,0,-24>,6}" + NL);
		out.write("\tcylinder {<-59,0,-36>,<59,0,-62>,6 open}" + NL + NL);
		out.write("\tsphere {<-35.95,0,57>,6}" + NL);
		out.write("\ttorus {18.45,6 clipped_by{plane{<40,0,-9>,0}} translate<-40,0,39>}" + NL);
		out.write("\tcylinder {<-44.05,0,21>,<35.95,0,3>,6 open}" + NL);
		out.write("\ttorus {18.45,6 clipped_by{plane{<-40,0,9>,0}} translate<40,0,21>}" + NL);
		out.write("\tcylinder {<44.05,0,39>,<0,0,49>,6 open}" + NL);
		out.write("\tsphere {<0,0,49>,6}" + NL);
		out.write("\tcylinder {<0,0,49>,<0,0,34>,6 open}" + NL);
		out.write("\tsphere {<0,0,34>,6}" + NL + NL);
		out.write("\ttorus {18.45,6 clipped_by{plane{<40,0,-9>,0}} translate<-40,0,99>}" + NL);
		out.write("\tcylinder {<-44.05,0,81>,<35.95,0,63>,6 open}" + NL);
		out.write("\ttorus {18.45,6 clipped_by{plane{<-40,0,9>,0}} translate<40,0,81>}" + NL);
		out.write("\tcylinder {<44.05,0,99>,<-35.95,0,117>,6 open}" + NL + NL);
		out.write("\tscale 4.5/128" + NL);
		out.write("}" + NL);
	}

	public static void writeFinishesAndMacros(Writer out) throws IOException {
		out.write("//// Finishes" + NL);
		out.write("#ifndef (L3FinishOpaque)" + NL);
		out.write("#declare L3FinishOpaque = finish {" + NL);
		out.write("\tambient L3Ambient" + NL);
		out.write("\tdiffuse L3Diffuse" + NL);
		out.write("\t#if (L3Quality >= 2)" + NL);
		out.write("\t\tphong 0.5" + NL);
		out.write("\t\tphong_size 40" + NL);
		out.write("\t\treflection 0.08" + NL);
		out.write("\t#end" + NL);
		out.write("}" + NL);
		out.write("#end" + NL + NL);

		out.write("#ifndef (L3FinishChrome)" + NL);
		out.write("#declare L3FinishChrome = finish {" + NL);
		out.write("\tambient 0.25" + NL);
		out.write("\tdiffuse 0.6" + NL);
		out.write("\t#if (L3Quality >= 2)" + NL);
		out.write("\t\tbrilliance 5" + NL);
		out.write("\t\tmetallic" + NL);
		out.write("\t\tspecular 0.80" + NL);
		out.write("\t\troughness 1/100" + NL);
		out.write("\t\treflection 0.65" + NL);
		out.write("\t#end" + NL);
		out.write("}" + NL);
		out.write("#end" + NL + NL);

		out.write("#ifndef (L3FinishPearlescent)" + NL);
		out.write("#declare L3FinishPearlescent = finish { L3FinishOpaque }" + NL);
		out.write("#end" + NL + NL);

		out.write("#ifndef (L3FinishRubber)" + NL);
		out.write("#declare L3FinishRubber = finish {" + NL);
		out.write("\tambient L3Ambient" + NL);
		out.write("\tdiffuse L3Diffuse" + NL);
		out.write("\t#if (L3Quality >= 2)" + NL);
		out.write("\t\tphong 0.1" + NL);
		out.write("\t\tphong_size 10" + NL);
		out.write("\t\treflection 0" + NL);
		out.write("\t#end" + NL);
		out.write("}" + NL);
		out.write("#end" + NL + NL);

		out.write("#ifndef (L3FinishMatte_metallic)" + NL);
		out.write("#declare L3FinishMatte_metallic = finish { L3FinishOpaque }" + NL);
		out.write("#end" + NL + NL);

		out.write("#ifndef (L3FinishMetal)" + NL);
		out.write("#declare L3FinishMetal = finish { L3FinishOpaque }" + NL);
		out.write("#end" + NL + NL);

		out.write("#ifndef (L3FinishTransparent)" + NL);
		out.write("#declare L3FinishTransparent = finish {" + NL);
		out.write("\tambient L3Ambient" + NL);
		out.write("\tdiffuse L3Diffuse" + NL);
		out.write("\t#if (L3Quality >= 2)" + NL);
		out.write("\t\tphong 0.5" + NL);
		out.write("\t\tphong_size 40" + NL);
		out.write("\t\treflection 0.2" + NL);
		out.write("\t#end" + NL);
		out.write("}" + NL);
		out.write("#end" + NL + NL + NL);

		out.write("//// Macros" + NL);
		writeTextureMacro(out, "L3TextureOpaqueRGB", "L3FinishOpaque");
		writeTextureMacro(out, "L3TextureChromeRGB", "L3FinishChrome");
		writeTextureMacro(out, "L3TexturePearlescentRGB", "L3FinishPearlescent");
		writeTextureMacro(out, "L3TextureRubberRGB", "L3FinishRubber");
		writeTextureMacro(out, "L3TextureMatte_metallicRGB", "L3FinishMatte_metallic");
		writeTextureMacro(out, "L3TextureMetalRGB", "L3FinishMetal");

		out.write("#ifndef (L3TextureTransparentRGBA)" + NL);
		out.write("#macro L3TextureTransparentRGBA(r,g,b,a)" + NL);
		out.write("// Alpha -> Filter: 255 -> 1.00, 128 -> 0.85, 0 -> 0" + NL);
		out.write("#local f = (a >= 128 ? 0.85 + (a-128) * 0.15 / (255-128) : a * 0.85 / 255);" + NL);
		out.write("texture {" + NL);
		out.write("\tpigment { rgb <r/255,g/255,b/255> #if (L3Quality > 1) filter f #end }" + NL);
		out.write("\tfinish { L3FinishTransparent }" + NL);
		out.write("\t#if (L3Bumps & (L3Quality > 1)) normal { L3NormalBumps } #end" + NL);
		out.write("}" + NL);
		out.write("#end" + NL);
		out.write("#end" + NL + NL);

		out.write("#ifndef (L3TextureSlope)" + NL);
		out.write("#macro L3TextureSlope(tex)" + NL);
		out.write("texture {" + NL);
		out.write("\ttex" + NL);
		out.write("\t#if (L3Quality > 1) normal { L3NormalSlope } #end" + NL);
		out.write("}" + NL);
		out.write("#end" + NL);
		out.write("#end" + NL + NL);

		out.write("#ifndef (L3Material)" + NL);
		out.write("#macro L3Material(tex)" + NL);
		out.write("material {" + NL);
		out.write("\ttexture { tex }" + NL);
		out.write("}" + NL);
		out.write("#end" + NL);
		out.write("#end" + NL + NL);

		out.write("#ifndef (L3MaterialT)" + NL);
		out.write("#macro L3MaterialT(tex)" + NL);
		out.write("material {" + NL);
		out.write("\ttexture { tex }" + NL);
		out.write("\t#if (L3Quality > 1)" + NL);
		out.write("\t\tinterior { ior L3Ior }" + NL);
		out.write("\t#end" + NL);
		out.write("}" + NL);
		out.write("#end" + NL);
		out.write("#end" + NL + NL + NL);
	}

	private static void writeTextureMacro(Writer out, String macroName, String finishName) throws IOException {
		out.write("#ifndef (" + macroName + ")" + NL);
		out.write("#macro " + macroName + "(r,g,b)" + NL);
		out.write("texture {" + NL);
		out.write("\tpigment { rgb <r/255,g/255,b/255> }" + NL);
		out.write("\tfinish { " + finishName + " }" + NL);
		out.write("\t#if (L3Bumps & (L3Quality > 1)) normal { L3NormalBumps } #end" + NL);
		out.write("}" + NL);
		out.write("#end" + NL);
		out.write("#end" + NL + NL);
	}

	public static void writeUsedColors(LoadedScene scene, Writer out) throws IOException {
		ColorRegistry registry = scene.getColorRegistry();
		for (Integer codeObj : scene.getUsedColorCodes()) {
			int code = codeObj.intValue();
			LDrawColor color = registry.resolve(code);
			writeColorDeclaration(color, out);
		}
	}

	private static void writeColorDeclaration(LDrawColor color, Writer out) throws IOException {
		String suffix = colorIdSuffix(color.getCode());
		String texName = "L3Texture" + suffix;
		String matName = "L3Color" + suffix;
		String sourceNote;
		if (color.getSource() == LDrawColor.Source.LDCONFIG) {
			sourceNote = " (from ldconfig.ldr)";
		} else if (color.getSource() == LDrawColor.Source.DIRECT) {
			sourceNote = " (direct color)";
		} else {
			sourceNote = " (default)";
		}

		out.write("//// Color " + suffix + " " + color.getName() + sourceNote + NL);
		out.write("#ifndef (" + texName + ")" + NL);
		out.write("#declare " + texName + " = " + buildTextureExpr(color) + NL);
		out.write("#end" + NL);
		out.write("#ifndef (" + texName + "_slope)" + NL);
		out.write("#declare " + texName + "_slope = L3TextureSlope(" + texName + ")" + NL);
		out.write("#end" + NL);
		String matMacro = color.isTransparent() ? "L3MaterialT" : "L3Material";
		out.write("#ifndef (" + matName + ")" + NL);
		out.write("#declare " + matName + " = " + matMacro + "(" + texName + ")" + NL);
		out.write("#end" + NL);
		out.write("#ifndef (" + matName + "_slope)" + NL);
		out.write("#declare " + matName + "_slope = " + matMacro + "(" + texName + "_slope)" + NL);
		out.write("#end" + NL + NL);
	}

	private static String buildTextureExpr(LDrawColor color) {
		ColorFinish finish = color.getFinish();
		int r = color.getRed();
		int g = color.getGreen();
		int b = color.getBlue();
		if (finish == ColorFinish.INVISIBLE) {
			return "texture { pigment { rgbt <0,0,0,1> } }";
		}
		if (finish == ColorFinish.TRANSPARENT || color.isTransparent()) {
			return "L3TextureTransparentRGBA(" + r + "," + g + "," + b + "," + color.getAlpha() + ")";
		}
		switch (finish) {
		case CHROME:
			return "L3TextureChromeRGB(" + r + "," + g + "," + b + ")";
		case PEARLESCENT:
			return "L3TexturePearlescentRGB(" + r + "," + g + "," + b + ")";
		case RUBBER:
			return "L3TextureRubberRGB(" + r + "," + g + "," + b + ")";
		case MATTE_METALLIC:
			return "L3TextureMatte_metallicRGB(" + r + "," + g + "," + b + ")";
		case METAL:
			return "L3TextureMetalRGB(" + r + "," + g + "," + b + ")";
		case OPAQUE:
		default:
			return "L3TextureOpaqueRGB(" + r + "," + g + "," + b + ")";
		}
	}

}
