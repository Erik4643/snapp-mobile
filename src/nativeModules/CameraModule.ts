import { NativeModules } from 'react-native'

import { CameraProps } from './types'

const { Camera, CameraIOSModule } = NativeModules

export default {
    Camera: Camera as CameraProps,
    CameraIOSModule,
}
