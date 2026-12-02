package com.qmetry.qaf.automation.ui;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.safari.SafariOptions;

import com.qmetry.qaf.automation.core.ConfigurationManager;

import io.github.bonigarcia.wdm.WebDriverManager;

public interface IBeforeLocalDriverInit {

	public static String CHROME_DRIVER_EXEC_PATH_KEY = "webdriver.chrome.driver";
	public static String FIREFOX_DRIVER_EXEC_PATH_KEY = "webdriver.firefox.driver";
	public static String EDGE_DRIVER_EXEC_PATH_KEY = "webdriver.edge.driver";

	default boolean hasLocalDriverExecPath(String key) {
		String chromeExecutablePath = ConfigurationManager.getBundle().getString(key, null);
		if(chromeExecutablePath==null) {
			chromeExecutablePath = ConfigurationManager.getBundle().getString("system."+key, null);
		}
		if(System.getProperty(key)!=null) {
			chromeExecutablePath = System.getProperty(key);
		}
		return chromeExecutablePath!=null;
	}

	default void setUpBrowserExec(Class<? extends WebDriver> of) {
		String className = of.getName().toUpperCase();

		if(className.contains("CHROMEDRIVER")) {



			if(!hasLocalDriverExecPath(CHROME_DRIVER_EXEC_PATH_KEY)) {
				WebDriverManager.chromedriver().setup();
			}

			return;
		}

		if(className.contains("FIREFOXDRIVER")) {
			if(!hasLocalDriverExecPath(FIREFOX_DRIVER_EXEC_PATH_KEY)) {
				WebDriverManager.firefoxdriver().setup();
			}
			return;
		}

		if(className.contains("EDGEDRIVER")) {

			if(!hasLocalDriverExecPath(EDGE_DRIVER_EXEC_PATH_KEY)) {
				WebDriverManager.edgedriver().setup();
			}
			return;
		}

		if(className.contains("SAFARIDRIVER")) {
			return ;
		}

		throw new UnsupportedBrowserException(className);
	}

	default String getChromiumPath() {
		return ConfigurationManager.getBundle().getString("webdriver.chromium.driver", "");
	};

	public static final Object WDM_LOCK = new Object();
	
	default String getDriverExecutablePath(Class<? extends WebDriver> of) {
		String driverExe = "";
		String className = of.getName().toUpperCase();
		if(className.contains("CHROMEDRIVER")) {
			driverExe = getChromiumPath();
			if("".equalsIgnoreCase(driverExe)) {
				synchronized (WDM_LOCK) {
					if(!hasLocalDriverExecPath(CHROME_DRIVER_EXEC_PATH_KEY)) {
						WebDriverManager wdm = WebDriverManager.chromedriver().avoidExport();
						wdm.setup();
						driverExe = wdm.getDownloadedDriverPath();
					}else {
						String chromeExecutablePath = ConfigurationManager.getBundle().getString(CHROME_DRIVER_EXEC_PATH_KEY, null);
						if(chromeExecutablePath==null) {
							chromeExecutablePath = ConfigurationManager.getBundle().getString("system."+CHROME_DRIVER_EXEC_PATH_KEY, null);
						}
						if(System.getProperty(CHROME_DRIVER_EXEC_PATH_KEY)!=null) {
							chromeExecutablePath = System.getProperty(CHROME_DRIVER_EXEC_PATH_KEY);
						}
					}
					//System.clearProperty(CHROME_DRIVER_EXEC_PATH_KEY);
				}
			}else {
				return driverExe;
			}
		}

		else if(className.contains("FIREFOXDRIVER")) {
			if(!hasLocalDriverExecPath(FIREFOX_DRIVER_EXEC_PATH_KEY)) {
				WebDriverManager wdm = WebDriverManager.firefoxdriver().avoidExport();
				wdm.setup();
				driverExe = wdm.getDownloadedDriverPath();
			}else {
				String chromeExecutablePath = ConfigurationManager.getBundle().getString(FIREFOX_DRIVER_EXEC_PATH_KEY, null);
				if(chromeExecutablePath==null) {
					chromeExecutablePath = ConfigurationManager.getBundle().getString("system."+FIREFOX_DRIVER_EXEC_PATH_KEY, null);
				}
				if(System.getProperty(FIREFOX_DRIVER_EXEC_PATH_KEY)!=null) {
					chromeExecutablePath = System.getProperty(FIREFOX_DRIVER_EXEC_PATH_KEY);
				}
			}
//			System.clearProperty(FIREFOX_DRIVER_EXEC_PATH_KEY);
		}

		else if(className.contains("EDGEDRIVER")) {
			if(!hasLocalDriverExecPath(EDGE_DRIVER_EXEC_PATH_KEY)) {
				WebDriverManager wdm = WebDriverManager.edgedriver().avoidExport();
				wdm.setup();
				driverExe = wdm.getDownloadedDriverPath();
			}else {
				String chromeExecutablePath = ConfigurationManager.getBundle().getString(EDGE_DRIVER_EXEC_PATH_KEY, null);
				if(chromeExecutablePath==null) {
					chromeExecutablePath = ConfigurationManager.getBundle().getString("system."+EDGE_DRIVER_EXEC_PATH_KEY, null);
				}
				if(System.getProperty(EDGE_DRIVER_EXEC_PATH_KEY)!=null) {
					chromeExecutablePath = System.getProperty(EDGE_DRIVER_EXEC_PATH_KEY);
				}
			}
//			System.clearProperty(EDGE_DRIVER_EXEC_PATH_KEY);
		}
		else if(className.contains("SAFARIDRIVER")) {
			return "";
		}
		return driverExe;
	}

	default AbstractDriverOptions<?> getDriverOptions(Class<? extends WebDriver> of, Capabilities capabilities) throws UnsupportedBrowserException{
		String className = of.getName().toUpperCase();
		AbstractDriverOptions<?> driverOptions = null;

		if(className.contains("CHROMEDRIVER")) {			
			driverOptions = new ChromeOptions();
		}

		else if(className.contains("FIREFOXDRIVER")) {
			driverOptions = new FirefoxOptions();
		}

		else if(className.contains("EDGEDRIVER")) {
			driverOptions = new EdgeOptions();
		}

		else if(className.contains("SAFARIDRIVER")) {
			driverOptions = new SafariOptions();
		}

		if(null != driverOptions) {

			Map<String, Object> capMap = capabilities.asMap();

			Set<Entry<String, Object>> capEntries = capMap.entrySet();

			for(Entry<String, Object> entry : capEntries) {
				Object value = entry.getValue();
				if( value instanceof Map) {
					Map<String, Object> optionsMap = (Map<String, Object>) entry.getValue();
					for(String key : optionsMap.keySet()) {
						if("args".equalsIgnoreCase(key) && optionsMap.get(key) instanceof List) {
							if (driverOptions instanceof ChromiumOptions) {
								((ChromiumOptions<?>)driverOptions).addArguments((List<String>) optionsMap.get(key));
							}
						}
						String chromiumExe = getChromiumPath();
						if(!"".equalsIgnoreCase(chromiumExe)) {
							if (driverOptions instanceof ChromiumOptions) {
								((ChromiumOptions<?>)driverOptions).setBinary(chromiumExe);
							}
						}
					}
					var options = driverOptions.merge(new DesiredCapabilities(optionsMap));
					driverOptions.merge(options);
				}else {
					driverOptions.setCapability(entry.getKey(), entry.getValue());
				}
			}
			return driverOptions;
		}

		throw new UnsupportedBrowserException(className);
	}

}
