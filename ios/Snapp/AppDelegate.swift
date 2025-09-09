import UIKit
import React
import React_RCTAppDelegate
import ReactAppDependencyProvider
import OZLivenessSDK

@main
class AppDelegate: RCTAppDelegate {

  override func application(
    _ application: UIApplication,
    didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey : Any]? = nil
  ) -> Bool {

    self.moduleName = "Snapp"
    self.dependencyProvider = RCTAppDependencyProvider()
    self.initialProps = [:]

    // --- License initialization ---
    if let licensePath = Bundle.main.path(forResource: "forensics", ofType: "license") {
        OZSDK(licenseSources: [.licenseFilePath(licensePath)]) { licenseData, error in
            if let error = error {
                print("License initialization failed: \(error.localizedDescription)")
            } else {
                print("License initialized successfully!")
            }
        }
    } else {
        print("License file NOT found in bundle")
    }
    // --- End of License initialization ---

    return super.application(application, didFinishLaunchingWithOptions: launchOptions)
  }

  override func sourceURL(for bridge: RCTBridge) -> URL? {
    self.bundleURL()
  }

  override func bundleURL() -> URL? {
#if DEBUG
    RCTBundleURLProvider.sharedSettings().jsBundleURL(forBundleRoot: "index")
#else
    Bundle.main.url(forResource: "main", withExtension: "jsbundle")
#endif
  }
}
