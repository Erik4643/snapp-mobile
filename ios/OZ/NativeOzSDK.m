//
//  NativeOzSDK.m
//  Snapp
//
//  Created by DigitAIPC on 21.08.25.
//
#import <React/RCTBridgeModule.h>

@interface RCT_EXTERN_MODULE(NativeOzSDK, NSObject)

RCT_EXTERN_METHOD(initializeSDKWithHost:(NSString *)host
                  login:(NSString *)login
                  password:(NSString *)password
                  callback:(RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(startLiveness:(RCTResponseSenderBlock)callback)
RCT_EXTERN_METHOD(initializeLicense:(RCTResponseSenderBlock)callback)

@end
