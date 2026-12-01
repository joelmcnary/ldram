/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldram.file.ActorLine;
import org.ldram.common.ldram.file.ActorPlaceHolder;
import org.ldram.common.ldram.file.ObjectEndLine;
import org.ldram.common.ldraw.file.BlankFileLine;
import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.Line;
import org.ldram.common.ldraw.file.OptionalLine;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.file.Triangle;
import org.ldram.common.ldraw.file.extensions.ProjectFileLine;
import org.ldram.common.ldraw.file.extensions.ProjectNoFileLine;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.util.LDrawLineType;

public class CreateLDrawLineCopyTest {

	@Test
	public void testBlankFileLineCopy() {
		// Given a BlankFileLine
		BlankFileLine line = new BlankFileLine();
		line.setLineType(LDrawLineType.COMMENT);
		line.setComment("A comment");
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof BlankFileLine);
		Assertions.assertTrue(toCopy != copiedLine);

		BlankFileLine copy = (BlankFileLine) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getComment(), copy.getComment());
		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());
	}

	@Test
	public void testCommentLineCopy() {
		// Given a Comment
		Comment line = new Comment();
		line.setLineType(LDrawLineType.COMMENT);
		line.setComment("A comment");
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof Comment);
		Assertions.assertTrue(toCopy != copiedLine);

		Comment copy = (Comment) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getComment(), copy.getComment());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());
	}

	@Test
	public void testLineCopy() {
		// Given a Line
		Line line = new Line();
		line.setLineType(LDrawLineType.LINE);
		line.setColor(14);
		line.setPoint1(new ThreeDPoint(0.0, 0.0, 0.0));
		line.setPoint2(new ThreeDPoint(1.0, 1.0, 1.0));
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof Line);
		Assertions.assertTrue(toCopy != copiedLine);

		Line copy = (Line) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getColor(), copy.getColor());

		CommonsTestUtil.assertPosition(line.getPoint1(), copy.getPoint1());
		Assertions.assertTrue(line.getPoint1() != copy.getPoint1());

		CommonsTestUtil.assertPosition(line.getPoint2(), copy.getPoint2());
		Assertions.assertTrue(line.getPoint2() != copy.getPoint2());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());
	}

	@Test
	public void testOptionalLineCopy() {
		// Given a OptionalLine
		OptionalLine line = new OptionalLine();
		line.setLineType(LDrawLineType.OPTIONAL_LINE);
		line.setColor(14);
		line.setPoint1(new ThreeDPoint(0.0, 0.0, 0.0));
		line.setPoint2(new ThreeDPoint(1.0, 1.0, 1.0));
		line.setControlPoint1(new ThreeDPoint(2.0, 2.0, 2.0));
		line.setControlPoint2(new ThreeDPoint(3.0, 3.0, 3.0));
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof OptionalLine);
		Assertions.assertTrue(toCopy != copiedLine);

		OptionalLine copy = (OptionalLine) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getColor(), copy.getColor());

		CommonsTestUtil.assertPosition(line.getPoint1(), copy.getPoint1());
		Assertions.assertTrue(line.getPoint1() != copy.getPoint1());

		CommonsTestUtil.assertPosition(line.getPoint2(), copy.getPoint2());
		Assertions.assertTrue(line.getPoint2() != copy.getPoint2());

		CommonsTestUtil.assertPosition(line.getControlPoint1(), copy.getControlPoint1());
		Assertions.assertTrue(line.getControlPoint1() != copy.getControlPoint1());

		CommonsTestUtil.assertPosition(line.getControlPoint2(), copy.getControlPoint2());
		Assertions.assertTrue(line.getControlPoint2() != copy.getControlPoint2());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());

	}

	@Test
	public void testQuadrilateralCopy() {
		// Given a Quadrilateral
		Quadrilateral line = new Quadrilateral();
		line.setLineType(LDrawLineType.QUADRILATERAL);
		line.setColor(14);
		line.setPoint1(new ThreeDPoint(0.0, 0.0, 0.0));
		line.setPoint2(new ThreeDPoint(1.0, 1.0, 1.0));
		line.setPoint3(new ThreeDPoint(2.0, 2.0, 2.0));
		line.setPoint4(new ThreeDPoint(3.0, 3.0, 3.0));
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof Quadrilateral);
		Assertions.assertTrue(toCopy != copiedLine);

		Quadrilateral copy = (Quadrilateral) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getColor(), copy.getColor());

		CommonsTestUtil.assertPosition(line.getPoint1(), copy.getPoint1());
		Assertions.assertTrue(line.getPoint1() != copy.getPoint1());

		CommonsTestUtil.assertPosition(line.getPoint2(), copy.getPoint2());
		Assertions.assertTrue(line.getPoint2() != copy.getPoint2());

		CommonsTestUtil.assertPosition(line.getPoint3(), copy.getPoint3());
		Assertions.assertTrue(line.getPoint3() != copy.getPoint3());

		CommonsTestUtil.assertPosition(line.getPoint4(), copy.getPoint4());
		Assertions.assertTrue(line.getPoint4() != copy.getPoint4());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());

	}

	@Test
	public void testTriangleCopy() {
		// Given a Triangle
		Triangle line = new Triangle();
		line.setLineType(LDrawLineType.TRIANGLE);
		line.setColor(14);
		line.setPoint1(new ThreeDPoint(0.0, 0.0, 0.0));
		line.setPoint2(new ThreeDPoint(1.0, 1.0, 1.0));
		line.setPoint3(new ThreeDPoint(2.0, 2.0, 2.0));
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof Triangle);
		Assertions.assertTrue(toCopy != copiedLine);

		Triangle copy = (Triangle) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getColor(), copy.getColor());

		CommonsTestUtil.assertPosition(line.getPoint1(), copy.getPoint1());
		Assertions.assertTrue(line.getPoint1() != copy.getPoint1());

		CommonsTestUtil.assertPosition(line.getPoint2(), copy.getPoint2());
		Assertions.assertTrue(line.getPoint2() != copy.getPoint2());

		CommonsTestUtil.assertPosition(line.getPoint3(), copy.getPoint3());
		Assertions.assertTrue(line.getPoint3() != copy.getPoint3());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());

	}

	@Test
	public void testSubFileReferenceCopy() {
		// Given a SubFileReference
		SubFileReference line = new SubFileReference();
		line.setLineType(LDrawLineType.SUB_FILE_REFERENCE);
		line.setColor(14);
		line.setSubFileName("SubTile.ldr");
		line.setTransformationMatrix(new TransformationMatrix(new ThreeDPoint(4.0, 4.0, 4.0),
				new double[][] {
							new double[] { 1.0, 0.0, 0.0 },
							new double[] { 0.0, 1.0, 0.0 },
							new double[] { 0.0, 0.0, 1.0 }
				}));
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof SubFileReference);
		Assertions.assertTrue(toCopy != copiedLine);

		SubFileReference copy = (SubFileReference) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getColor(), copy.getColor());

		CommonsTestUtil.assertTransformationMatrix(line.getTransformationMatrix(), copy.getTransformationMatrix());
		Assertions.assertTrue(line.getTransformationMatrix() != copy.getTransformationMatrix());

		Assertions.assertEquals(line.getSubFileName(), copy.getSubFileName());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());

	}

	@Test
	public void testProjectFileLineCopy() {
		// Given a ProjectFileLine
		ProjectFileLine line = new ProjectFileLine("Bob.ldr");
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof ProjectFileLine);
		Assertions.assertTrue(toCopy != copiedLine);

		ProjectFileLine copy = (ProjectFileLine) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getComment(), copy.getComment());
		Assertions.assertEquals(line.getFileName(), copy.getFileName());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());

	}

	@Test
	public void testProjectNoFileLineCopy() {
		// Given a ProjectNoFileLine
		ProjectNoFileLine line = new ProjectNoFileLine();
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof ProjectNoFileLine);
		Assertions.assertTrue(toCopy != copiedLine);

		ProjectNoFileLine copy = (ProjectNoFileLine) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getComment(), copy.getComment());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());

	}

	@Test
	public void testObjectEndLineCopy() {
		// Given a ObjectEndLine
		ObjectEndLine line = new ObjectEndLine();
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof ObjectEndLine);
		Assertions.assertTrue(toCopy != copiedLine);

		ObjectEndLine copy = (ObjectEndLine) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getComment(), copy.getComment());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());

	}

	@Test
	public void testActorPlaceHolderCopy() {
		// Given a ActorPlaceHolder
		ActorPlaceHolder line = new ActorPlaceHolder("Bob", UUID.randomUUID().toString());
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof ActorPlaceHolder);
		Assertions.assertTrue(toCopy != copiedLine);

		ActorPlaceHolder copy = (ActorPlaceHolder) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getActorName(), copy.getActorName());
		Assertions.assertEquals(line.getActorId(), copy.getActorId());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());

	}

	@Test
	public void testActorLineCopy() {
		// Given a ActorLine
		ActorLine line = new ActorLine(
				"LDRAM NAME LightSabre ISA Doodad ROTATION_POINT !{30.0,50.0,60.0} ALPHA 255 START ");
		LDrawFileLine toCopy = line;

		// When a copy is made of it
		LDrawFileLine copiedLine = toCopy.createCopy();

		// Then the copy matches the original
		Assertions.assertTrue(copiedLine instanceof ActorLine);
		Assertions.assertTrue(toCopy != copiedLine);

		ActorLine copy = (ActorLine) copiedLine;

		Assertions.assertEquals(line.getLineType(), copy.getLineType());
		Assertions.assertEquals(line.getComment(), copy.getComment());
		Assertions.assertEquals(line.getIsaList(), copy.getIsaList());
		Assertions.assertFalse(line.getIsaList() == copy.getIsaList());
		Assertions.assertEquals(line.getActorName(), copy.getActorName());
		Assertions.assertEquals(line.getAlpha(), copy.getAlpha());
		CommonsTestUtil.assertTransformationMatrix(line.getRelativeMatrix(), copy.getRelativeMatrix());
		CommonsTestUtil.assertPosition(line.getRotationPoint(), copy.getRotationPoint());

		Assertions.assertEquals(line, copy);
		Assertions.assertEquals(line.hashCode(), copy.hashCode());

	}

}
