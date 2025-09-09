#import <React/RCTBridgeModule.h>
#import <Contacts/Contacts.h>

@interface ContactsManager : NSObject <RCTBridgeModule>
@end

@implementation ContactsManager

RCT_EXPORT_MODULE();

RCT_EXPORT_METHOD(requestContactsPermission:(RCTPromiseResolveBlock)resolve
                  rejecter:(RCTPromiseRejectBlock)reject)
{
  CNContactStore *store = [[CNContactStore alloc] init];

  [store requestAccessForEntityType:CNEntityTypeContacts completionHandler:^(BOOL granted, NSError * _Nullable error) {
    if (granted) {
      resolve(@(YES));
    } else {
      reject(@"no_access", @"Permission denied", error);
    }
  }];
}

RCT_EXPORT_METHOD(getContacts:(RCTPromiseResolveBlock)resolve
                  rejecter:(RCTPromiseRejectBlock)reject)
{
  CNContactStore *store = [[CNContactStore alloc] init];

  [store requestAccessForEntityType:CNEntityTypeContacts completionHandler:^(BOOL granted, NSError * _Nullable error) {
    if (!granted) {
      reject(@"no_access", @"Access to contacts was denied", error);
      return;
    }

    NSArray *keys = @[CNContactGivenNameKey, CNContactFamilyNameKey, CNContactPhoneNumbersKey];
    CNContactFetchRequest *request = [[CNContactFetchRequest alloc] initWithKeysToFetch:keys];

    NSMutableArray *contactsArray = [NSMutableArray new];
    NSError *fetchError = nil;

    BOOL success = [store enumerateContactsWithFetchRequest:request error:&fetchError usingBlock:^(CNContact * _Nonnull contact, BOOL * _Nonnull stop) {
      NSMutableDictionary *contactDict = [NSMutableDictionary new];
      contactDict[@"givenName"] = contact.givenName ?: @"";
      contactDict[@"familyName"] = contact.familyName ?: @"";

      NSMutableArray *phones = [NSMutableArray new];
      for (CNLabeledValue *labeledValue in contact.phoneNumbers) {
        CNPhoneNumber *phoneNumber = labeledValue.value;
        [phones addObject:phoneNumber.stringValue];
      }
      contactDict[@"phoneNumbers"] = phones;

      [contactsArray addObject:contactDict];
    }];

    if (!success) {
      reject(@"error_fetching_contacts", @"Error fetching contacts", fetchError);
    } else {
      resolve(contactsArray);
    }
  }];
}

@end
