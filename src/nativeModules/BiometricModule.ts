import { NativeModules, Platform } from 'react-native'
import { PLATFORM } from 'src/enums/general'

const { BiometricModule, FaceIDModule } = NativeModules

const authenticateWithBiometrics = async () => {
    if (Platform.OS === PLATFORM.IOS) {
        try {
            return await new Promise((resolve, reject) => {
                FaceIDModule.authenticateWithFaceID((error: string, message: string) => {
                    if (error) {
                        if (error === 'User canceled' || error === 'Authentication was canceled') {
                            reject({ canceled: true })
                        } else {
                            reject(error)
                        }
                    } else {
                        resolve(message)
                    }
                })
            })
        } catch (error) {
            return error
        }
    } else if (Platform.OS === PLATFORM.ANDROID) {
        const result = await BiometricModule.authenticate()
        try {
            return result
        } catch (error) {
            return error
        }
    } else {
        return null
    }
}

const isBiometricAvailable = Platform.OS === PLATFORM.ANDROID ? BiometricModule?.isBiometricAvailable : undefined

export default {
    authenticateWithBiometrics,
    isBiometricAvailable: isBiometricAvailable,
}
