/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file;

import java.util.List;

import org.ldram.common.ldraw.file.extensions.ProjectFileLine;

public class ProjectFile {

	public java.util.List<LDrawFile> contentFiles = new java.util.ArrayList<LDrawFile>();
	public java.util.Map<String, LDrawFile> filesIndex = new java.util.HashMap<String, LDrawFile>();

	public void addFile(LDrawFile subFile) {
		contentFiles.add(subFile);
		filesIndex.put(subFile.getFileName(), subFile);
	}

	public void removeFile(LDrawFile subFile) {
		contentFiles.remove(subFile);
		filesIndex.remove(subFile.getFileName());
	}

	public List<LDrawFile> getSubFiles() {
		return contentFiles;
	}

	public boolean containsFile(String fileName) {
		return filesIndex.containsKey(fileName);
	}

	public LDrawFile getFile(String fileName) {
		return filesIndex.get(fileName);
	}

	public LDrawFile duplicateFile(LDrawFile fileToDuplicate, String newName) {
		LDrawFile newFile = new LDrawFile();
		for (LDrawFileLine line : fileToDuplicate.getFileLineList()) {
			LDrawFileLine ldfl = (LDrawFileLine) line.createCopy();
			newFile.addToFileLineList(ldfl);
			if (ldfl instanceof ProjectFileLine) {
				ProjectFileLine pfl = (ProjectFileLine) ldfl;
				pfl.setFileName(newName);
			}
		}
		newFile.setFileName(newName);
		this.addFile(newFile);
		return newFile;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((this.contentFiles == null) ? 0
				: this.contentFiles.hashCode());
		result = prime * result
				+ ((this.filesIndex == null) ? 0 : this.filesIndex.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		ProjectFile other = (ProjectFile) obj;
		if (this.contentFiles == null) {
			if (other.contentFiles != null) {
				return false;
			}
		} else {

			if (other.contentFiles == null) {
				return false;
			} else {
				int thisSize = this.contentFiles.size();
				int thatSize = other.contentFiles.size();

				if (thisSize != thatSize) {
					return false;
				} else {
					for (int index = 0; index < thisSize; index++) {
						LDrawFile thisFile = this.contentFiles.get(index);
						LDrawFile thatFile = other.contentFiles.get(index);

						if (thisFile == null && thatFile == null) {
							; // continue evaluating
						} else if (thisFile == null || thatFile == null) {
							return false;
						} else {

							if (!thisFile.equals(thatFile)) {
								return false;
							}
						}
					}
				}
			}
		}
		if (this.filesIndex == null) {
			if (other.filesIndex != null) {
				return false;
			}
		} else if (!this.filesIndex.equals(other.filesIndex)) {
			return false;
		}
		return true;
	}
}
