import { t } from 'i18next'
import { Alert, Linking, Platform } from 'react-native'
import { request, PERMISSIONS, RESULTS, Permission } from 'react-native-permissions'
import { PERMISSION_TYPE, PLATFORM } from 'src/enums/general'

const showBlockedAlert = (label: string) => {
    Alert.alert(t('permissionRequired'), `${label} permission is permanently denied. Open settings to enable.`, [
        { text: t('cancel'), style: 'cancel' },
        {
            text: t('openSettings'),
            onPress: () => Linking.openSettings(),
        },
    ])
}

const showDeniedAlert = (label: string) => {
    Alert.alert(`${label} ${t('permissionRequired')}`, `${t('needAccess')} ${label.toLowerCase()}.`, [
        { text: t('ok'), style: 'cancel' },
    ])
}

export const requestPermission = async (permissionType: Permission, label: string): Promise<boolean> => {
    try {
        const permissionStatus = await request(permissionType)

        switch (permissionStatus) {
            case RESULTS.GRANTED:
                return true
            case RESULTS.DENIED:
                showDeniedAlert(label)
                return false
            case RESULTS.BLOCKED:
                showBlockedAlert(label)
                return false
            default:
                return false
        }
    } catch (error) {
        console.error(`${label} permission request error:`, error)
        return false
    }
}

export const requestCameraPermission = async (): Promise<boolean> => {
    const permissionType: Permission =
        Platform.OS === PLATFORM.ANDROID ? PERMISSIONS.ANDROID.CAMERA : PERMISSIONS.IOS.CAMERA

    return requestPermission(permissionType, PERMISSION_TYPE.CAMERA)
}

export const requestGalleryPermission = async (): Promise<boolean> => {
    let permissionType: Permission
    if (Platform.OS === PLATFORM.IOS) {
        permissionType = PERMISSIONS.IOS.PHOTO_LIBRARY
    } else if (Number(Platform.Version) >= 33) {
        permissionType = PERMISSIONS.ANDROID.READ_MEDIA_IMAGES
    } else {
        permissionType = PERMISSIONS.ANDROID.READ_EXTERNAL_STORAGE
    }

    return requestPermission(permissionType, PERMISSION_TYPE.GALLERY)
}
