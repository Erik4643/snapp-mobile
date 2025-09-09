//
//  NativeOzSDK.swift
//  Snapp
//
//  Created by DigitAIPC on 21.08.25.

import Foundation
import UIKit
import React
import OZLivenessSDK

@objc(NativeOzSDK)
class NativeOzSDK: NSObject {
  
  private var livenessCallback: RCTResponseSenderBlock?
  private var licenseCallback: RCTResponseSenderBlock?
  
  
  @objc(initializeSDKWithHost:login:password:callback:)
  func initializeSDK(
    host: String,
    login: String,
    password: String,
    callback: @escaping RCTResponseSenderBlock
  ) {
    OZSDK.setApiConnection(
      Connection.fromCredentials(
        host: host,
        login: login,
        password: password
      )
    ) { token, error in
      DispatchQueue.main.async {
        if let error = error {
          callback([error.localizedDescription, NSNull()])
        } else {
          callback([NSNull(), token ?? ""])
        }
      }
    }
  }
  
  // MARK: - License Init
  @objc
  func initializeLicense(_ callback: @escaping RCTResponseSenderBlock) {
    self.licenseCallback = callback
    
    guard let licensePath = Bundle.main.path(forResource: "forensics", ofType: "license") else {
      DispatchQueue.main.async { [weak self] in
        self?.licenseCallback?(["License file not found", NSNull()])
        self?.licenseCallback = nil
      }
      return
    }
    
    OZSDK(licenseSources: [.licenseFilePath(licensePath)]) { _, error in
      DispatchQueue.main.async { [weak self] in
        guard let self = self else { return }
        if let error = error {
          self.licenseCallback?([error.localizedDescription, NSNull()])
        } else {
          self.licenseCallback?([NSNull(), "License initialized"])
        }
        self.licenseCallback = nil
      }
    }
  }
  
  
  // MARK: - Liveness
  @objc
  func startLiveness(_ callback: @escaping RCTResponseSenderBlock) {
    self.livenessCallback = callback
    
    DispatchQueue.main.async { [weak self] in
      guard let self = self else { return }
      
      guard let rootVC = UIApplication.shared
        .connectedScenes
        .compactMap({ $0 as? UIWindowScene })
        .flatMap({ $0.windows })
        .first(where: { $0.isKeyWindow })?
        .rootViewController else {
        self.finishLiveness(error: "No root view controller found")
        return
      }
      
      let presenter = NativeOzSDK.topViewController(from: rootVC)
      
      do {
        let verificationVC = try OZSDK.createVerificationVCWithDelegate(
          self,
          actions: [.selfie],
          cameraPosition: .front
        )
        presenter.present(verificationVC, animated: true, completion: nil)
      } catch {
        self.finishLiveness(error: "Failed to create verification VC: \(error.localizedDescription)")
      }
    }
  }
  
  // MARK: - Helpers
  private static func topViewController(from vc: UIViewController) -> UIViewController {
    if let nav = vc as? UINavigationController {
      return topViewController(from: nav.visibleViewController ?? nav)
    } else if let tab = vc as? UITabBarController {
      return topViewController(from: tab.selectedViewController ?? tab)
    } else if let presented = vc.presentedViewController {
      return topViewController(from: presented)
    }
    return vc
  }
  
  private func finishLiveness(error: String? = nil, results: [OZMedia]? = nil) {
      let workItem = DispatchWorkItem { [weak self] in
          guard let self = self, let cb = self.livenessCallback else { return }

          if let error = error {
              cb([error, NSNull()])
          } else {
            let serializedResults = results?.map { media -> [String: Any] in
                var dict: [String: Any] = [:]
                if let bestShot = media.bestShotURL {
                    dict["image"] = bestShot.absoluteString
                }
                if let video = media.videoURL {
                    dict["video"] = video.absoluteString
                }
                return dict
            } ?? []

              cb([NSNull(), ["passed": true, "media": serializedResults]])
          }

          self.livenessCallback = nil
      }

      DispatchQueue.main.async(execute: workItem)
  }
  
}

// MARK: - OZLivenessDelegate

extension NativeOzSDK: OZLivenessDelegate {

    // Optional status (nullable)
    func onError(status: OZVerificationStatus?) {
        if let status = status {
            print("❌ Liveness error: \(status)")
            finishLiveness(error: "\(status)")
        } else {
            print("❌ Liveness error: unknown")
            finishLiveness(error: "Unknown error")
        }
    }

    func onOZLivenessResult(results: [OZMedia]) {
        print("✅ Liveness results: \(results)")
        finishLiveness(results: results)
    }

    func onUserCanceled() {
        print("🙅 User canceled")
        finishLiveness(error: "User canceled")
    }

    func onFlowFinished() {
        print("ℹ️ Flow finished")
    }
}

