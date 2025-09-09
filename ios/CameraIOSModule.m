//
//  CameraIOSModule.m
//  Snapp
//
//  Created by DigitAIPC on 23.04.25.
//

#import <React/RCTBridgeModule.h>

@interface RCT_EXTERN_MODULE(CameraIOSModule, NSObject)

RCT_EXTERN_METHOD(openCamera:(RCTPromiseResolveBlock)resolve
                  rejecter:(RCTPromiseRejectBlock)reject)

RCT_EXTERN_METHOD(openGallery:(RCTPromiseResolveBlock)resolve
                  rejecter:(RCTPromiseRejectBlock)reject)

@end
