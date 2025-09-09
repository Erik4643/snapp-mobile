//
//  FaceIDModule.m
//  Snapp
//
//  Created by DigitAIPC on 28.04.25.
//

#import <React/RCTBridgeModule.h>
#import "React/RCTLog.h"

@interface RCT_EXTERN_MODULE(FaceIDModule, NSObject)

RCT_EXTERN_METHOD(authenticateWithFaceID:(RCTResponseSenderBlock)callback)

@end

