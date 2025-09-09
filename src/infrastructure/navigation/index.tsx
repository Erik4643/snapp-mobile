// import React, { useEffect } from 'react'
//
// import { createNativeStackNavigator } from '@react-navigation/native-stack'
// import { AuthNavigator } from 'infrastructure/navigation/main/auth.navigation'
// import { AppTabNavigator } from 'infrastructure/navigation/tab/app.tab.navigator'
// import { NAVIGATION } from 'src/enums/navigation.enums'
// import { resetRoot } from 'src/helpers/navigationService'
// import useAppSelector from 'src/hooks/useAppSelector'
// import SelectLanguageScreen from 'src/screens/LoginRegister/SelectLanguage'
//
// import { getAuthState } from 'src/store/auth/selector'
// import { selectIsFirstLaunch } from 'src/store/launch/selector'
//
// import { LOADING_STATUSES } from 'enums/general'
//
// const Stack = createNativeStackNavigator()
//
// const Navigation = () => {
//     const { isFirstLaunch, isFirstLaunchStatus } = useAppSelector(selectIsFirstLaunch)
//     const { isAuthenticated } = useAppSelector(getAuthState)
//
//     useEffect(() => {
//         if (!isAuthenticated) {
//             resetRoot(NAVIGATION.AUTH)
//         }
//     }, [isAuthenticated])
//
//     if (isFirstLaunchStatus === LOADING_STATUSES.PENDING) {
//         return null
//     }
//     return (
//         <>
//             <Stack.Navigator screenOptions={{ headerShown: false }}>
//                 {isFirstLaunch && <Stack.Screen name={NAVIGATION.SELECT_LANGUAGE} component={SelectLanguageScreen} />}
//                 <Stack.Screen name={NAVIGATION.AUTH} component={AuthNavigator} />
//                 <Stack.Screen name={NAVIGATION.APP_TAB} component={AppTabNavigator} />
//             </Stack.Navigator>
//         </>
//     )
// }
//
// export default Navigation
