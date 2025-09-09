// import { NativeModules } from 'react-native';

// const { NativeOzSDK } = NativeModules;

// type SdkConfig = {
//   username: string;
//   password: string;
//   environment: 'sandbox' | 'production';
// };

// const initSdk = (config: SdkConfig): Promise<string> => {
//   return new Promise((resolve, reject) => {
//     NativeOzSDK.initializeSDKWithHost(
//       config.environment === 'sandbox'
//         ? 'https://sandbox.ohio.ozforensics.com'
//         : 'https://prod.ohio.ozforensics.com',
//       config.username,
//       config.password,
//       (err: any, token: string) => {
//         if (err) {reject(err);}
//         else {resolve(token);}
//       }
//     );
//   });
// };

// const startLiveness = (): Promise<{ image?: string; video?: string }> => {
//   return new Promise((resolve, reject) => {
//     NativeOzSDK.startLiveness((err: any, result: any) => {
//       if (err) {return reject(err);}

//       if (!result?.media?.length) {return resolve({});}

//       const media = result.media[0];

//       const image = media.image ? media.image.replace(/^Optional\((.*)\)$/, '$1') : undefined;
//       const video = media.video ? media.video.replace(/^Optional\((.*)\)$/, '$1') : undefined;

//       resolve({ image, video });
//     });
//   });
// };

// export default { initSdk, startLiveness };
import { NativeModules, Platform } from 'react-native';

const { OzLivenessModule, NativeOzSDK } = NativeModules;
const SDK = Platform.OS === 'ios' ? NativeOzSDK : OzLivenessModule;
console.log("NativeModules", NativeModules);

type SdkConfig = {
  username: string;
  password: string;
  environment: 'sandbox' | 'production';
};

// initSdk
export const initSdk = async (config: SdkConfig): Promise<string> => {
  if (Platform.OS === 'ios') {
    // iOS uses callback
    return new Promise((resolve, reject) => {
      SDK.initializeSDKWithHost(
        config.environment === 'sandbox'
          ? 'https://sandbox.ohio.ozforensics.com'
          : 'https://prod.ohio.ozforensics.com',
        config.username,
        config.password,
        (err: any, token: string) => {
          if (err) {reject(err);}
          else {resolve(token);}
        }
      );
    });
  } else {
    // Android uses Promise
    return SDK.initializeSDKWithHost(
      config.environment === 'sandbox'
        ? 'https://sandbox.ohio.ozforensics.com'
        : 'https://prod.ohio.ozforensics.com',
      config.username,
      config.password
    );
  }
};

// startLiveness
export const startLiveness = async (): Promise<{ image?: string; video?: string }> => {

  if (Platform.OS === 'ios') {
    return new Promise((resolve, reject) => {
      SDK.startLiveness((err: any, result: any) => {
        if (err) {return reject(err);}
        if (!result?.media?.length) {return resolve({});}
        const media = result.media[0];
        resolve({
          image: media.image?.replace(/^Optional\((.*)\)$/, '$1'),
          video: media.video?.replace(/^Optional\((.*)\)$/, '$1'),
        });
      });
    });
  } else {
      
    const result = await SDK.startLiveness();

    return {
      image: result?.image ?? undefined,
      video: result?.video ?? undefined,
    };
  }
};

export default { initSdk, startLiveness };
