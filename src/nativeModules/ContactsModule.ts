import { NativeModules, PermissionsAndroid, Platform } from 'react-native'
import { PLATFORM } from 'src/enums/general'

const { Contacts, ContactsManager } = NativeModules
export const requestContactsPermission = async () => {
    if (Platform.OS === PLATFORM.IOS) {
        try {
            const granted = await ContactsManager.requestContactsPermission()
            return granted
        } catch (error) {
            console.error('Error requesting contacts permission:', error)
            return false
        }
    } else {
        try {
            const granted = await PermissionsAndroid.request(PermissionsAndroid.PERMISSIONS.READ_CONTACTS, {
                title: 'Contacts Permission',
                message: 'This app needs access to your contacts',
                buttonPositive: 'OK',
            })

            if (granted === PermissionsAndroid.RESULTS.GRANTED) {
                return true
            } else {
                return false
            }
        } catch (error) {
            console.error('Error requesting contacts permission on Android:', error)
            return false
        }
    }
}
export const fetchContacts = async () => {
    try {
        if (Platform.OS === PLATFORM.IOS) {
            const permissionGranted = await requestContactsPermission()
            if (!permissionGranted) {
                throw new Error('Permission denied')
            }
            const contacts = await ContactsManager.getContacts()
            return contacts
        } else {
            const contacts = await Contacts.getContacts()
            return contacts
        }
    } catch (error) {
        console.error('Error fetching contacts:', error)
        throw error
    }
}
