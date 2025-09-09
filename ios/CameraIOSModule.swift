//
//  CameraIOSModule.swift
//  Snapp
//
//  Created by DigitAIPC on 23.04.25.
//

import AVFoundation
import UIKit
import Photos
import React
import UniformTypeIdentifiers
import MobileCoreServices

@objc(CameraIOSModule)
class CameraIOSModule: NSObject, RCTBridgeModule, UIImagePickerControllerDelegate, UINavigationControllerDelegate {
    
    @objc static func moduleName() -> String {
        return "CameraIOSModule"
    }

    @objc static func requiresMainQueueSetup() -> Bool {
        return true
    }
    
    private var resolvePromise: RCTPromiseResolveBlock?
    private var rejectPromise: RCTPromiseRejectBlock?
    private var imagePicker: UIImagePickerController?
    
    @objc func openCamera(_ resolve: @escaping RCTPromiseResolveBlock, rejecter reject: @escaping RCTPromiseRejectBlock) {
        #if targetEnvironment(simulator)
        resolve(["uri": "https://via.placeholder.com/300", "type": "image/jpeg"])
        #else
        DispatchQueue.main.async {
            self.openImagePicker(sourceType: .camera, resolve: resolve, reject: reject)
        }
        #endif
    }

    @objc func openGallery(_ resolve: @escaping RCTPromiseResolveBlock, rejecter reject: @escaping RCTPromiseRejectBlock) {
        DispatchQueue.main.async {
            self.openImagePicker(sourceType: .photoLibrary, resolve: resolve, reject: reject)
        }
    }

    private func openImagePicker(sourceType: UIImagePickerController.SourceType, resolve: @escaping RCTPromiseResolveBlock, reject: @escaping RCTPromiseRejectBlock) {
        DispatchQueue.main.async {
            print("📸 Checking source availability for: \(sourceType)")
            guard UIImagePickerController.isSourceTypeAvailable(sourceType) else {
                print("Source unavailable: \(sourceType)")
                reject("SOURCE_UNAVAILABLE", "Requested source is not available", nil)
                return
            }

            self.resolvePromise = resolve
            self.rejectPromise = reject

            let imagePicker = UIImagePickerController()
            imagePicker.sourceType = sourceType
            imagePicker.delegate = self
            imagePicker.mediaTypes = ["public.image"]

            guard let rootVC = UIApplication.shared.connectedScenes
                .compactMap({ $0 as? UIWindowScene })
                .flatMap({ $0.windows })
                .first(where: { $0.isKeyWindow })?.rootViewController else {
                    print("No Root View Controller")
                    reject("NO_ROOT_VC", "Could not find root view controller", nil)
                    return
                }

            print("Presenting Image Picker for: \(sourceType)")

            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                rootVC.present(imagePicker, animated: true)
            }
        }
    }

    func imagePickerController(_ picker: UIImagePickerController, didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey : Any]) {
        picker.dismiss(animated: true) {
            self.imagePicker = nil
        }

        if picker.sourceType == .camera {
            handleCameraImage(info: info)
        } else {
            handleLibraryImage(info: info)
        }
    }

    func imagePickerControllerDidCancel(_ picker: UIImagePickerController) {
        picker.dismiss(animated: true) {
            self.imagePicker = nil
        }

        rejectPromise?("USER_CANCELLED", "User cancelled image selection", nil)
        clearPromises()
    }

    private func handleCameraImage(info: [UIImagePickerController.InfoKey : Any]) {
        guard let image = info[.originalImage] as? UIImage else {
            rejectPromise?("NO_IMAGE", "Failed to capture image", nil)
            clearPromises()
            return
        }

        guard let url = saveImageToTempDirectory(image: image) else {
            rejectPromise?("SAVE_ERROR", "Failed to save image", nil)
            clearPromises()
            return
        }

        resolvePromise?(["uri": url.absoluteString, "type": "image/jpeg"])
        clearPromises()
    }

    private func handleLibraryImage(info: [UIImagePickerController.InfoKey : Any]) {
        guard let url = info[.imageURL] as? URL else {
            rejectPromise?("NO_URL", "Failed to get image URL", nil)
            clearPromises()
            return
        }

        resolvePromise?(["uri": url.absoluteString, "type": url.mimeType])
        clearPromises()
    }

    private func saveImageToTempDirectory(image: UIImage) -> URL? {
        guard let data = image.jpegData(compressionQuality: 0.9) else { return nil }
        let tempDir = FileManager.default.temporaryDirectory
        let fileName = "snapp_\(Int(Date().timeIntervalSince1970)).jpg"
        let fileURL = tempDir.appendingPathComponent(fileName)

        do {
            try data.write(to: fileURL)
            return fileURL
        } catch {
            return nil
        }
    }

    private func clearPromises() {
        resolvePromise = nil
        rejectPromise = nil
    }
}

extension URL {
    var mimeType: String {
        let pathExtension = self.pathExtension

        // Use UTType for iOS 14+
        if #available(iOS 14.0, *) {
            if let uti = UTType(filenameExtension: pathExtension)?.preferredMIMEType {
                return uti
            }
        } else {
            // Use MobileCoreServices for iOS 13 and earlier
            if let uti = UTTypeCreatePreferredIdentifierForTag(kUTTagClassFilenameExtension, pathExtension as CFString, nil)?.takeRetainedValue() {
                if let mimeType = UTTypeCopyPreferredTagWithClass(uti, kUTTagClassMIMEType)?.takeRetainedValue() {
                    return mimeType as String
                }
            }
        }

        return "application/octet-stream"
    }
}
