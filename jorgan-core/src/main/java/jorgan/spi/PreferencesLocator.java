/*
 * jOrgan - Java Virtual Organ
 * Copyright (C) 2003 Sven Meier
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */
package jorgan.spi;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Locator of the file containing the preferences of a specific version.
 * <p>
 * Each version keeps its preferences in a separate file, so different versions
 * can be used side by side. The first time a version is started, it takes over
 * the preferences of the latest version preceding it.
 */
class PreferencesLocator {

	private static Logger logger = Logger.getLogger(PreferencesLocator.class
			.getName());

	private static final Pattern VERSION = Pattern
			.compile("(\\d{1,9})(?:\\.(\\d{1,9}))?");

	private final File directory;

	private final String architecture;

	PreferencesLocator(File directory, String architecture) {
		this.directory = directory;
		this.architecture = architecture;
	}

	/**
	 * Locate the preferences of the given version.
	 * 
	 * @param version
	 *            compatible part of a version
	 * @return file, doesn't exist if there are no preferences to start with
	 */
	File locate(String version) {
		File file = new File(directory, getPrefix() + version + getSuffix());

		if (!file.exists()) {
			File previous = getPrevious(version);
			if (previous != null) {
				try {
					Files.copy(previous.toPath(), file.toPath());

					logger.info("preferences taken over from '" + previous
							+ "'");
				} catch (IOException ex) {
					logger.log(Level.WARNING,
							"preferences could not be taken over from '"
									+ previous + "'", ex);
				}
			}
		}

		return file;
	}

	/**
	 * Get the preferences of the latest version preceding the given version.
	 */
	private File getPrevious(String version) {
		int[] current = parse(version);
		if (current == null) {
			return null;
		}

		File[] files = directory.listFiles();
		if (files == null) {
			return null;
		}

		File previous = null;
		int[] previousVersion = null;
		for (File file : files) {
			String name = file.getName();
			if (!name.startsWith(getPrefix()) || !name.endsWith(getSuffix())
					|| !file.isFile()) {
				continue;
			}

			int[] candidate = parse(name.substring(getPrefix().length(),
					name.length() - getSuffix().length()));
			if (candidate != null
					&& compare(candidate, current) < 0
					&& (previousVersion == null || compare(candidate,
							previousVersion) > 0)) {
				previous = file;
				previousVersion = candidate;
			}
		}
		return previous;
	}

	private String getPrefix() {
		return "jorgan-" + architecture + "-";
	}

	private String getSuffix() {
		return ".properties";
	}

	/**
	 * @return major and minor or <code>null</code> if not a numbered version,
	 *         e.g. "development"
	 */
	private static int[] parse(String version) {
		Matcher matcher = VERSION.matcher(version);
		if (!matcher.matches()) {
			return null;
		}

		String minor = matcher.group(2);
		return new int[] { Integer.parseInt(matcher.group(1)),
				minor == null ? 0 : Integer.parseInt(minor) };
	}

	private static int compare(int[] version1, int[] version2) {
		if (version1[0] != version2[0]) {
			return Integer.compare(version1[0], version2[0]);
		}
		return Integer.compare(version1[1], version2[1]);
	}
}
