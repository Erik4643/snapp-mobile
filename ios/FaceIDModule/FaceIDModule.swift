//
//  FaceIDModule.swift
//  Snapp
//
//  Created by DigitAIPC on 28.04.25.
//

import Foundation
import LocalAuthentication

@objc(FaceIDModule)
class FaceIDModule: NSObject {
  
  @objc func authenticateWithFaceID(_ callback: @escaping RCTResponseSenderBlock) {
    let context = LAContext()
    var error: NSError?
    
    if context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error) {
      context.evaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, localizedReason: "Please authenticate with Face ID") { (success, authenticationError) in
        DispatchQueue.main.async {
          if success {
            callback([NSNull(), "Authentication successful"])
          } else {
            if let laError = authenticationError as? LAError, laError.code == .userCancel {
              callback(["Authentication was canceled"])
            } else {
              callback([authenticationError?.localizedDescription ?? "Unknown error"])
            }
          }
        }
      }
    } else {
      callback([error?.localizedDescription ?? "Biometric authentication not available"])
    }
  }
}
