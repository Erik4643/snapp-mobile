//
//  ContactsManager.swift
//  Snapp
//
//  Created by DigitAIPC on 29.04.25.
//

import Foundation
import Contacts

class ContactsManager: NSObject {

  @objc
  static func requiresMainQueueSetup() -> Bool {
    return false
  }
  
  @objc
  func getContacts(_ resolve: @escaping RCTPromiseResolveBlock,
                   rejecter reject: @escaping RCTPromiseRejectBlock) {
    let store = CNContactStore()
    
    store.requestAccess(for: .contacts) { granted, error in
      if !granted {
        reject("no_access", "Access to contacts was denied", error)
        return
      }
      
      let keys: [CNKeyDescriptor] = [CNContactGivenNameKey as CNKeyDescriptor,
                                     CNContactFamilyNameKey as CNKeyDescriptor,
                                     CNContactPhoneNumbersKey as CNKeyDescriptor]
      let request = CNContactFetchRequest(keysToFetch: keys)
      var contactsArray: [[String: Any]] = []
      
      do {
        try store.enumerateContacts(with: request) { contact, stop in
          var contactDict: [String: Any] = [:]
          contactDict["givenName"] = contact.givenName
          contactDict["familyName"] = contact.familyName
          let phoneNumbers = contact.phoneNumbers.map { $0.value.stringValue }
          contactDict["phoneNumbers"] = phoneNumbers
          contactsArray.append(contactDict)
        }
        resolve(contactsArray)
      } catch let fetchError {
        reject("error_fetching_contacts", "Error fetching contacts", fetchError)
      }
    }
  }
}
