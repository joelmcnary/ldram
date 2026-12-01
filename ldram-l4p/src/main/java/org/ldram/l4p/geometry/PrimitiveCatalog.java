/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.geometry;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.file.Triangle;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.l4p.model.BoundingBox;

import lombok.Getter;

public final class PrimitiveCatalog {

	private static final Pattern NUMERIC_DIR_PREFIX = Pattern.compile("^\\d+/(.+)$");
	private static final Pattern RING_PATTERN = Pattern.compile("^(?:(1-4|2-4|3-4|4-4|1-8|3-8))?rin(?:g)?(\\d+)\\.dat$");
	private static final Pattern CONE_PATTERN = Pattern.compile("^(1-4|2-4|3-4|4-4)con(\\d+)\\.dat$");
	private static final Pattern TORUS_PATTERN = Pattern.compile("^t(04|08)([ioq])(\\d{4})\\.dat$");

	@Getter
	public static class PrimitiveEquivalent {
		private final String normalizedName;
		private final String povCode;
		private final BoundingBox boundingBox;
		private final boolean stud;

		public PrimitiveEquivalent(String normalizedName, String povCode, BoundingBox boundingBox, boolean stud) {
			this.normalizedName = normalizedName;
			this.povCode = povCode;
			this.boundingBox = boundingBox;
			this.stud = stud;
		}
	}

	private static final Map<String, PrimitiveEquivalent> FIXED_PRIMITIVES = new LinkedHashMap<>();

	static {
		// Studs
		register("stud.dat", "\n#if (L3Quality >= 3)\nunion {\n#end\n"
				+ "\tcylinder { <0,0,0>, <0,-4,0>, 6 }\n"
				+ "#if (L3Quality >= 3)\n\tobject { L3Logo translate <0,-4,0> }\n}\n#end",
				new BoundingBox(-6, -4, -6, 6, 0, 6), true);

		register("stud2.dat", "\n#if (L3Quality >= 4)\nunion {\n#end\n"
				+ "\tdifference {\n\t\tcylinder { <0,0,0>, <0,-4,0>, 6 }\n\t\tcylinder { <0,1,0>, <0,-5,0>, 4 }\n\t}\n"
				+ "#if (L3Quality >= 4)\n\tobject { L3Logo translate <0,-4,0> }\n}\n#end",
				new BoundingBox(-6, -4, -6, 6, 0, 6), true);

		register("stud3.dat", "cylinder { <0,0,0>, <0,-4,0>, 4 }",
				new BoundingBox(-4, -4, -4, 4, 0, 4), true);

		register("stud4.dat", "difference {\n\tcylinder { <0,0,0>, <0,-4,0>, 8 }\n\tcylinder { <0,1,0>, <0,-5,0>, 6 }\n}",
				new BoundingBox(-8, -4, -8, 8, 0, 8), true);

		register("stud6.dat", "difference {\n\tcylinder { <0,0,0>, <0,-4,0>, 6 }\n\tcylinder { <0,1,0>, <0,-5,0>, 4 }\n}",
				new BoundingBox(-6, -4, -6, 6, 0, 6), true);

		register("stud6a.dat", "cylinder { <0,0,0>, <0,-4,0>, 6 open }",
				new BoundingBox(-6, -4, -6, 6, 0, 6), true);

		register("stud10.dat", "cylinder { <0,0,0>, <0,-4,0>, 6 }",
				new BoundingBox(-6, -4, -6, 6, 0, 6), true);

		// Open Cylinders
		register("4-4cyli.dat", "cylinder { <0,0,0>, <0,1,0>, 1 open }",
				new BoundingBox(-1, 0, -1, 1, 1, 1), false);
		register("2-4cyli.dat", "cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { plane { -z, 0 } } }",
				new BoundingBox(-1, 0, 0, 1, 1, 1), false);
		register("1-4cyli.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { box { <0,-0.01,0>, <1.01,1.01,1.01> } } }",
				new BoundingBox(0, 0, 0, 1, 1, 1), false);
		register("3-4cyli.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { box { <-1.01,-0.01,-1.01>, <0,1.01,0> inverse } } }",
				new BoundingBox(-1, 0, -1, 1, 1, 1), false);
		register("1-8cyli.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { intersection { plane { -z, 0 } plane { <-1,0,1>, 0 } } } }",
				new BoundingBox(0.707107, 0, 0, 1, 1, 0.707107), false);
		register("3-8cyli.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { intersection { plane { -z, 0 } plane { <-1,0,-1>, 0 } } } }",
				new BoundingBox(-0.707107, 0, 0, 1, 1, 1), false);
		register("1-6cyli.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { intersection { plane { -z, 0 } plane { <-0.866025,0,0.5>, 0 } } } }",
				new BoundingBox(0.5, 0, 0, 1, 1, 0.866025), false);
		register("1-16cyli.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { intersection { plane { -z, 0 } plane { <-0.382683,0,0.923880>, 0 } } } }",
				new BoundingBox(0.923880, 0, 0, 1, 1, 0.382683), false);

		// Capped Cylinders
		register("4-4cylc.dat", "cylinder { <0,0,0>, <0,1,0>, 1 }",
				new BoundingBox(-1, 0, -1, 1, 1, 1), false);
		register("2-4cylc.dat", "intersection { cylinder { <0,0,0>, <0,1,0>, 1 } plane { -z, 0 } }",
				new BoundingBox(-1, 0, 0, 1, 1, 1), false);
		register("1-4cylc.dat", "intersection { cylinder { <0,0,0>, <0,1,0>, 1 } box { <0,0,0>, <1,1,1> } }",
				new BoundingBox(0, 0, 0, 1, 1, 1), false);

		// Slanted Cylinders
		register("1-4cyls.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { intersection { box { <0,-0.01,0>, <1.01,1.01,1.01> } plane { <1,1,0>, 1 } } } }",
				new BoundingBox(0, 0, 0, 1, 1, 1), false);
		register("1-4cyls2.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { intersection { box { <0,-0.01,0>, <1.01,1.01,1.01> } plane { <-1,1,0>, 0 } } } }",
				new BoundingBox(0, 0, 0, 1, 1, 1), false);
		register("2-4cyls.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { intersection { plane { -z, 0 } plane { <1,1,0>, 1 } } } }",
				new BoundingBox(-1, 0, 0, 1, 1, 1), false);
		register("3-8cyls.dat",
				"cylinder { <0,0,0>, <0,1,0>, 1 open clipped_by { intersection { plane { -z, 0 } plane { <-1,0,-1>, 0 } plane { <1,1,0>, 1 } } } }",
				new BoundingBox(-0.707107, 0, 0, 1, 1, 1), false);

		// Curved cylinder
		register("1-4ccyli.dat", "torus { 1, 1 clipped_by { box { <0,-1,0>, <2,1,2> } } }",
				new BoundingBox(0, -1, 0, 2, 1, 2), false);

		// Discs
		register("4-4disc.dat", "disc { <0,0,0>, <0,1,0>, 1 }",
				new BoundingBox(-1, 0, -1, 1, 0, 1), false);
		register("2-4disc.dat", "disc { <0,0,0>, <0,1,0>, 1 clipped_by { plane { -z, 0 } } }",
				new BoundingBox(-1, 0, 0, 1, 0, 1), false);
		register("1-4disc.dat", "disc { <0,0,0>, <0,1,0>, 1 clipped_by { box { <0,-1,0>, <1.01,1,1.01> } } }",
				new BoundingBox(0, 0, 0, 1, 0, 1), false);
		register("3-4disc.dat", "disc { <0,0,0>, <0,1,0>, 1 clipped_by { box { <-1.01,-1,-1.01>, <0,1,0> inverse } } }",
				new BoundingBox(-1, 0, -1, 1, 0, 1), false);
		register("1-8disc.dat",
				"disc { <0,0,0>, <0,1,0>, 1 clipped_by { intersection { plane { -z, 0 } plane { <-1,0,1>, 0 } } } }",
				new BoundingBox(0, 0, 0, 1, 0, 0.707107), false);

		// Negative Discs (unit square corners outside unit circle)
		register("1-4ndis.dat",
				"polygon { 5, <0,0,0>, <1,0,0>, <1,0,1>, <0,0,1>, <0,0,0> clipped_by { cylinder { <0,-1,0>, <0,1,0>, 1 inverse } } }",
				new BoundingBox(0, 0, 0, 1, 0, 1), false);
		register("2-4ndis.dat",
				"polygon { 5, <-1,0,0>, <1,0,0>, <1,0,1>, <-1,0,1>, <-1,0,0> clipped_by { cylinder { <0,-1,0>, <0,1,0>, 1 inverse } } }",
				new BoundingBox(-1, 0, 0, 1, 0, 1), false);
		register("3-4ndis.dat",
				"polygon { 5, <-1,0,-1>, <1,0,-1>, <1,0,1>, <-1,0,1>, <-1,0,-1> clipped_by { intersection { cylinder { <0,-1,0>, <0,1,0>, 1 inverse } box { <-1.01,-1,-1.01>, <0,1,0> inverse } } } }",
				new BoundingBox(-1, 0, -1, 1, 0, 1), false);
		register("4-4ndis.dat",
				"polygon { 5, <-1,0,-1>, <1,0,-1>, <1,0,1>, <-1,0,1>, <-1,0,-1> clipped_by { cylinder { <0,-1,0>, <0,1,0>, 1 inverse } } }",
				new BoundingBox(-1, 0, -1, 1, 0, 1), false);
		register("1-8ndis.dat",
				"polygon { 4, <0,0,0>, <1,0,0>, <1,0,1>, <0,0,0> clipped_by { cylinder { <0,-1,0>, <0,1,0>, 1 inverse } } }",
				new BoundingBox(0.707107, 0, 0, 1, 0, 1), false);

		// Chord
		register("1-4chrd.dat", "disc { <0,0,0>, <0,1,0>, 1 clipped_by { plane { <-1,0,-1>, -1 } } }",
				new BoundingBox(0, 0, 0, 1, 0, 1), false);

		// Spheres
		register("8-8sphe.dat", "sphere { <0,0,0>, 1 }",
				new BoundingBox(-1, -1, -1, 1, 1, 1), false);
		register("4-8sphe.dat", "sphere { <0,0,0>, 1 clipped_by { plane { -y, 0 } } }",
				new BoundingBox(-1, 0, -1, 1, 1, 1), false);
		register("2-8sphe.dat", "sphere { <0,0,0>, 1 clipped_by { intersection { plane { -y, 0 } plane { -z, 0 } } } }",
				new BoundingBox(-1, 0, 0, 1, 1, 1), false);
		register("1-8sphe.dat", "sphere { <0,0,0>, 1 clipped_by { box { <0,0,0>, <1.01,1.01,1.01> } } }",
				new BoundingBox(0, 0, 0, 1, 1, 1), false);
		register("1-8sphc.dat", "sphere { <0,0,0>, 1 clipped_by { box { <0,0,0>, <1.01,1.01,1.01> } } }",
				new BoundingBox(0, 0, 0, 1, 1, 1), false);

		// Technic Axle
		register("axle.dat", "intersection {\n"
				+ "\tcylinder { <0,0,0>, <0,1,0>, 6 }\n"
				+ "\tunion {\n"
				+ "\t\tbox { <-6,0,-2.25>, <6,1,2.25> }\n"
				+ "\t\tbox { <-2.25,0,-6>, <2.25,1,6> }\n"
				+ "\t}\n}",
				new BoundingBox(-6, 0, -6, 6, 1, 6), false);
	}

	private PrimitiveCatalog() {
	}

	private static void register(String name, String povCode, BoundingBox bbox, boolean stud) {
		FIXED_PRIMITIVES.put(name.toLowerCase(Locale.ROOT), new PrimitiveEquivalent(name.toLowerCase(Locale.ROOT),
				povCode, bbox, stud));
	}

	/**
	 * Strips numeric hi-res primitive subdirectories (e.g. "48\\1-4cyli.dat" ->
	 * "1-4cyli.dat").
	 */
	public static String stripNumericPrimitiveDir(String reference) {
		if (reference == null) {
			return "";
		}
		String norm = reference.trim().replace('\\', '/').toLowerCase(Locale.ROOT);
		Matcher m = NUMERIC_DIR_PREFIX.matcher(norm);
		if (m.matches()) {
			return m.group(1);
		}
		return norm;
	}

	public static boolean isStudPrimitive(String reference) {
		String base = stripNumericPrimitiveDir(reference);
		PrimitiveEquivalent eq = FIXED_PRIMITIVES.get(base);
		return eq != null && eq.isStud();
	}

	public static PrimitiveEquivalent lookup(String reference) {
		String base = stripNumericPrimitiveDir(reference);
		PrimitiveEquivalent fixed = FIXED_PRIMITIVES.get(base);
		if (fixed != null) {
			return fixed;
		}

		// Parametric Rings: [frac]rin[g]N.dat -> disc inner N, outer N+1
		Matcher ringMatcher = RING_PATTERN.matcher(base);
		if (ringMatcher.matches()) {
			String frac = ringMatcher.group(1);
			int n = Integer.parseInt(ringMatcher.group(2));
			int outer = n + 1;
			String clip = angularClipForDisc(frac, outer);
			String code = clip == null
					? "disc { <0,0,0>, <0,1,0>, " + outer + ", " + n + " }"
					: "disc { <0,0,0>, <0,1,0>, " + outer + ", " + n + " clipped_by { " + clip + " } }";
			return new PrimitiveEquivalent(base, code, angularBBox(frac, outer, 0, 0), false);
		}

		// Parametric Cones: fracconN.dat -> cone base N+1 at y=0, top N at y=1
		Matcher coneMatcher = CONE_PATTERN.matcher(base);
		if (coneMatcher.matches()) {
			String frac = coneMatcher.group(1);
			int n = Integer.parseInt(coneMatcher.group(2));
			int baseR = n + 1;
			String clip = angularClipForCylinder(frac, baseR);
			String code = clip == null
					? "cone { <0,0,0>, " + baseR + ", <0,1,0>, " + n + " open }"
					: "cone { <0,0,0>, " + baseR + ", <0,1,0>, " + n + " open clipped_by { " + clip + " } }";
			return new PrimitiveEquivalent(base, code, angularBBox(frac, baseR, 0, 1), false);
		}

		// Parametric Tori: t04[i|o|q]FFFF.dat / t08[i|o|q]FFFF.dat
		Matcher torusMatcher = TORUS_PATTERN.matcher(base);
		if (torusMatcher.matches()) {
			String seg = torusMatcher.group(1);
			String kind = torusMatcher.group(2);
			int ffff = Integer.parseInt(torusMatcher.group(3));
			double minor = ffff / 10000.0;
			String minorExpr = ffff + "/9999";
			String clip;
			if ("o".equals(kind)) {
				clip = "difference {\n\t\tbox { <0,0,0>, <2,1,2> }\n\t\tcylinder { <0,0,0>, <0,1,0>, 1 open }\n\t}";
			} else if ("i".equals(kind)) {
				clip = "intersection {\n\t\tbox { <0,0,0>, <2,1,2> }\n\t\tcylinder { <0,0,0>, <0,1,0>, 1 }\n\t}";
			} else {
				clip = "04".equals(seg)
						? "box { <0,-1,0>, <2,1,2> }"
						: "intersection { box { <0,-1,0>, <2,1,2> } plane { <-1,0,1>, 0 } }";
			}
			String code = "torus {\n\t1, " + minorExpr + "\n\tclipped_by {\n\t\t" + clip + "\n\t}\n}";
			BoundingBox bbox = "q".equals(kind)
					? new BoundingBox(0, -minor, 0, 1 + minor, minor, 1 + minor)
					: new BoundingBox(0, 0, 0, 1 + minor, minor, 1 + minor);
			return new PrimitiveEquivalent(base, code, bbox, false);
		}

		return null;
	}

	private static String angularClipForDisc(String frac, int r) {
		if (frac == null || "4-4".equals(frac)) {
			return null;
		}
		double ext = r + 0.01;
		switch (frac) {
		case "1-4":
			return "box { <0,-1,0>, <" + ext + ",1," + ext + "> }";
		case "2-4":
			return "plane { -z, 0 }";
		case "3-4":
			return "box { <" + (-ext) + ",-1," + (-ext) + ">, <0,1,0> inverse }";
		case "1-8":
			return "intersection { plane { -z, 0 } plane { <-1,0,1>, 0 } }";
		case "3-8":
			return "intersection { plane { -z, 0 } plane { <-1,0,-1>, 0 } }";
		default:
			return null;
		}
	}

	private static String angularClipForCylinder(String frac, int r) {
		if (frac == null || "4-4".equals(frac)) {
			return null;
		}
		double ext = r + 0.01;
		switch (frac) {
		case "1-4":
			return "box { <0,-0.01,0>, <" + ext + ",1.01," + ext + "> }";
		case "2-4":
			return "plane { -z, 0 }";
		case "3-4":
			return "box { <" + (-ext) + ",-0.01," + (-ext) + ">, <0,1.01,0> inverse }";
		default:
			return null;
		}
	}

	private static BoundingBox angularBBox(String frac, double r, double minY, double maxY) {
		if ("1-4".equals(frac)) {
			return new BoundingBox(0, minY, 0, r, maxY, r);
		} else if ("2-4".equals(frac)) {
			return new BoundingBox(-r, minY, 0, r, maxY, r);
		} else if ("1-8".equals(frac)) {
			return new BoundingBox(0, minY, 0, r, maxY, r * 0.707107);
		} else if ("3-8".equals(frac)) {
			return new BoundingBox(-r * 0.707107, minY, 0, r, maxY, r);
		}
		return new BoundingBox(-r, minY, -r, r, maxY, r);
	}

	public static List<String> listSupportedPrimitiveNames() {
		List<String> names = new ArrayList<>(FIXED_PRIMITIVES.keySet());
		names.add("ring<N>.dat / rin<N>.dat (any N)");
		names.add("1-4ring<N>.dat / 1-4rin<N>.dat (any N)");
		names.add("2-4ring<N>.dat / 2-4rin<N>.dat (any N)");
		names.add("3-4ring<N>.dat / 3-4rin<N>.dat (any N)");
		names.add("4-4ring<N>.dat / 4-4rin<N>.dat (any N)");
		names.add("1-8ring<N>.dat / 1-8rin<N>.dat (any N)");
		names.add("3-8ring<N>.dat / 3-8rin<N>.dat (any N)");
		names.add("1-4con<N>.dat / 2-4con<N>.dat / 3-4con<N>.dat / 4-4con<N>.dat (any N)");
		names.add("t04i<FFFF>.dat / t04o<FFFF>.dat / t04q<FFFF>.dat (any FFFF)");
		names.add("t08i<FFFF>.dat / t08o<FFFF>.dat / t08q<FFFF>.dat (any FFFF)");
		return Collections.unmodifiableList(names);
	}

	public static String checkPrimitivesDirectory(File pDir) {
		StringBuilder sb = new StringBuilder();
		if (pDir == null || !pDir.isDirectory()) {
			return "Primitives directory (P) not found." + System.lineSeparator();
		}
		int[] totals = new int[2]; // [totalFiles, substCount]
		scanPrimitivesDir(pDir, "", sb, totals);
		int pct = totals[0] == 0 ? 0 : (int) Math.round(100.0 * totals[1] / totals[0]);
		sb.append("Primitives in P: ").append(totals[0]).append(System.lineSeparator());
		sb.append("POV substitutes: ").append(totals[1]).append(" (").append(pct).append("%)")
				.append(System.lineSeparator());
		return sb.toString();
	}

	private static void scanPrimitivesDir(File dir, String prefix, StringBuilder sb, int[] totals) {
		File[] entries = dir.listFiles();
		if (entries == null) {
			return;
		}
		List<File> sorted = new ArrayList<>();
		Collections.addAll(sorted, entries);
		sorted.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));

		int countInDir = 0;
		for (File entry : sorted) {
			if (entry.isDirectory()) {
				String subPrefix = prefix.isEmpty() ? entry.getName() + "\\" : prefix + entry.getName() + "\\";
				scanPrimitivesDir(entry, subPrefix, sb, totals);
			} else if (entry.getName().toLowerCase(Locale.ROOT).endsWith(".dat")) {
				countInDir++;
				totals[0]++;
				String relName = prefix + entry.getName();
				String status;
				if (lookup(relName) != null) {
					status = "L3P";
					totals[1]++;
				} else if (isLinesOnlyPrimitive(entry)) {
					status = "irrelevant";
				} else {
					status = "";
				}
				sb.append(String.format(Locale.ROOT, "%-20s %s%n", relName, status));
			}
		}
		sb.append(countInDir).append(" files in ").append(dir.getAbsolutePath()).append(" checked.")
				.append(System.lineSeparator());
	}

	private static boolean isLinesOnlyPrimitive(File file) {
		try {
			LDrawFile parsed = LDrawFileReader.readFileTolerant(file).getValue();
			for (LDrawFileLine line : parsed.getFileLineList()) {
				if (line instanceof Triangle || line instanceof Quadrilateral || line instanceof SubFileReference) {
					return false;
				}
			}
			return true;
		} catch (Exception e) {
			return false;
		}
	}

}
