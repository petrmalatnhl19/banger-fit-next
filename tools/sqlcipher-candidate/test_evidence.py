"""Require execution evidence for all synthetic Android security tests."""
from pathlib import Path
import xml.etree.ElementTree as ET

root = Path("core/data/build/outputs/androidTest-results/connected")
expected = {
    "EncryptedJournalCandidateTest": {
        "encryptedRoundTripAndWrongKeyPreserveRecords", "nativeIdentityAndPageIntegrity",
    },
    "KeystoreEnvelopeCandidateTest": {
        "randomNonceRoundTripAndAuthenticatedContext", "wrongAndMissingKeyDoNotRegenerate",
        "atomicEnvelopeRoundTripAndFailedWritePreserveKey", "strictEnvelopeRejectsTruncationTrailingDataAndUnknownVersion",
    },
    "KeyLifecycleDecisionCandidateTest": {
        "onlyTwoCompleteStatesAreEligibleAcrossAllCombinations", "completeStatesDoNotConfuseCreationAndOpen",
    },
    "KeyLifecycleCoordinatorCandidateTest": {
        "interruptedInitializationNeverRegeneratesOrOpensPartialState",
        "explicitFirstInitializationThenExistingOpenDoesNotCreateAgain",
        "readyMarkerCommittedBeforeInterruptedAcknowledgmentAllowsExistingOnly",
    },
    "JournalCrossProcessCandidateTest": {
        "remoteProcessExcludesLocalWriterAndDeathReleasesLock",
        "remoteDeathAfterDurablePendingMarkerBlocksNewKeyAndDatabase",
        "remoteDeathAfterWrappingKeyPreservesEnvelopeAndBlocksInitialization",
        "remoteDeathAfterReadyMarkerReopensExistingVerifiedDatabase",
        "remoteDeathPreservesAuthenticatedRecoveryIntent",
        "remoteDeathDuringAuthenticatedWritePreservesEvidence",
        "remoteInterruptedJournalBlocksExistingDatabaseWrite",
    },
    "JournalExclusiveLockCandidateTest": {
        "competingWriterIsRejectedAndLaterObtainsLock", "callbackFailureReleasesLockWithoutRemovingFile",
        "nestedWriterRejectedBeforeOpeningAnotherDescriptor",
    },
    "JournalFileStateCandidateTest": {
        "absentAndOrphanAndMainArtifactsAreDistinct", "missingParentOrWrongObjectTypesAreUnknownNotFresh",
    },
    "JournalIntegratedBackendCandidateTest": {
        "explicitInitializationAndRestartPreserveSyntheticRecord",
        "missingSyntheticKeystoreAliasBlocksRecreationAndPreservesFiles",
        "interruptedPendingMarkerBlocksAutomaticRetry",
        "damagedHeaderAndPageAreRejectedWithoutChangingEvidence",
        "unexpectedWalIsPreservedBeforeAnyDatabaseOpen",
        "missingAfterSuccessfulPreflightDoesNotRecreate",
        "existingVersionZeroIsNeverTreatedAsFreshDatabase",
        "nativeWritableCorruptionHandlerPreservesMalformedSchema",
        "ordinarySqlErrorDoesNotTriggerRecoveryOrLoseRecords",
    },
    "JournalAuthenticationKeyCandidateTest": {"dedicatedKeyAuthenticatesAndRejectsTampering"},
    "JournalPersistentCandidateTest": {
        "persistentJournalRejectsUnauthorizedAndDamagedState",
        "authenticatedCompleteJournalWithoutIndependentAnchorHoldsRetirement",
    },
    "JournalFreshKeyRestoreCandidateTest": {
        "logicalRestoreReencryptsRowsUnderFreshKeyAndPreservesSource",
    },
    "PortableBackupEnvelopeCandidateTest": {
        "pythonPortableFixturesAuthenticateOnAndroidAndRejectTampering",
    },
    "JournalGenerationSwitchCandidateTest": {
        "atomicGenerationSwitchRetainsBothEncryptedDatabasesAndHoldsWrites",
        "remoteDeathAfterPointerSwitchPreservesBothSlotsAndIntent",
        "remoteDeathAfterSwitchedJournalPreservesBothSlotsAndBlocksWrites",
        "completedTwoSlotRecoveryRequiresAnchorAndAdmitsOnlyReplacement",
    },
    "JournalTransactionAdmissionCandidateTest": {
        "staleUnknownAndDuplicateWritesPreserveCommittedRow",
        "authenticatedCompleteJournalWithoutIndependentAnchorDeniesDatabaseWrite",
        "stagedJournalIoFailurePreservesExistingDatabaseAndDeniesWrite",
    },
    "JournalEnvelopeStoreCandidateTest": {
        "freshEnvelopeAuthenticatesAndCannotBeReplaced", "corruptAndPartialEnvelopeEvidenceIsPreserved",
    },
    "JournalInitializationMarkerCandidateTest": {
        "markerTransitionsAreDurableAcrossNewInstancesAndCannotRegress",
        "malformedAndRecoveryArtifactsArePreservedWithoutAutomaticRepair",
    },
}
passed = {name: set() for name in expected}
for report in root.rglob("TEST-*.xml"):
    for case in ET.parse(report).getroot().iter("testcase"):
        cls = case.get("classname", "").rsplit(".", 1)[-1]
        if cls not in expected:
            continue
        if any(case.find(tag) is not None for tag in ("failure", "error", "skipped")):
            raise SystemExit(f"Synthetic Android security test failed or skipped: {cls}")
        passed[cls].add(case.get("name", "").split("[")[0])
for cls, names in expected.items():
    if not names <= passed[cls]:
        raise SystemExit(f"Missing {cls} tests: {names - passed[cls]}")
    print(f"{cls} Android tests executed successfully: {len(names)}")
