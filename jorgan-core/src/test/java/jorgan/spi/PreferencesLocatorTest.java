package jorgan.spi;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import junit.framework.TestCase;

public class PreferencesLocatorTest extends TestCase {

	private File directory;

	private PreferencesLocator locator;

	@Override
	protected void setUp() throws Exception {
		directory = Files.createTempDirectory("jorgan").toFile();

		locator = new PreferencesLocator(directory, "amd64");
	}

	@Override
	protected void tearDown() throws Exception {
		for (File file : directory.listFiles()) {
			file.delete();
		}
		directory.delete();
	}

	public void testNoPreferences() throws Exception {
		File file = locator.locate("4.7");

		assertEquals("jorgan-amd64-4.7.properties", file.getName());
		assertFalse(file.exists());
	}

	public void testExistingPreferencesAreKept() throws Exception {
		write("jorgan-amd64-4.6.properties", "4.6");
		write("jorgan-amd64-4.7.properties", "4.7");

		assertEquals("4.7", read(locator.locate("4.7")));
	}

	public void testLatestPrecedingVersionIsTakenOver() throws Exception {
		write("jorgan-amd64-3.21.properties", "3.21");
		write("jorgan-amd64-4.9.properties", "4.9");
		write("jorgan-amd64-4.10.properties", "4.10");
		write("jorgan-amd64-4.12.properties", "4.12");

		File file = locator.locate("4.11");

		assertEquals("jorgan-amd64-4.11.properties", file.getName());
		assertEquals("4.10", read(file));
		assertEquals("4.10", read(new File(directory,
				"jorgan-amd64-4.10.properties")));
	}

	public void testMajorVersion() throws Exception {
		write("jorgan-amd64-4.7.properties", "4.7");

		assertEquals("4.7", read(locator.locate("5")));
	}

	public void testUnrelatedFilesAreIgnored() throws Exception {
		write("jorgan-x86-4.6.properties", "x86");
		write("jorgan-amd64-development.properties", "development");
		write("jorgan-amd64-4.6.properties.bak", "backup");
		write("jorgan-amd64-.properties", "empty");
		write("logging.properties", "logging");

		assertFalse(locator.locate("4.7").exists());
	}

	public void testDevelopmentTakesNothingOver() throws Exception {
		write("jorgan-amd64-4.6.properties", "4.6");

		assertFalse(locator.locate("development").exists());
	}

	private void write(String name, String content) throws IOException {
		Files.write(new File(directory, name).toPath(), content.getBytes());
	}

	private String read(File file) throws IOException {
		return new String(Files.readAllBytes(file.toPath()));
	}
}
