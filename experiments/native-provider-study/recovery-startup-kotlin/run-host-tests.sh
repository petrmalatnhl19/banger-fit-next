#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
for tool in kotlinc java timeout; do command -v "$tool" >/dev/null || { echo "Missing tool: $tool" >&2; exit 1; }; done
tmp="$(mktemp -d)"
trap 'rm -rf -- "$tmp"' EXIT
sources=(RecoveryClassifier.kt ClassifierTest.kt GenerationGate.kt GenerationGateTest.kt RecoveryCoordinator.kt CoordinatorTest.kt KeyLifecycle.kt KeyLifecycleTest.kt TransactionEvidence.kt TransactionEvidenceTest.kt JournalRecord.kt JournalRecordTest.kt JournalCodec.kt JournalCodecTest.kt JournalAuthenticator.kt JournalAuthenticatorTest.kt JournalFileStore.kt JournalFileStoreTest.kt JournalAnchor.kt JournalAnchorTest.kt JournalRestartTest.kt RecoveryWriteAdmission.kt RecoveryWriteAdmissionTest.kt RecoveryTransactionAdmission.kt RecoveryTransactionAdmissionTest.kt VerifiedGenerationResolver.kt VerifiedGenerationResolverTest.kt VerifiedRecoveryTransactionOwner.kt VerifiedRecoveryTransactionOwnerTest.kt)
tests=(ClassifierTestKt GenerationGateTestKt CoordinatorTestKt KeyLifecycleTestKt TransactionEvidenceTestKt JournalRecordTestKt JournalCodecTestKt JournalAuthenticatorTestKt JournalFileStoreTestKt JournalAnchorTestKt JournalRestartTestKt RecoveryWriteAdmissionTestKt RecoveryTransactionAdmissionTestKt VerifiedGenerationResolverTestKt VerifiedRecoveryTransactionOwnerTestKt)
fixtures=../../../tools/sqlcipher-candidate/fixtures
sources+=("$fixtures/JournalExclusiveLockCandidate.kt" "$fixtures/JournalInventoryCandidate.kt" JournalInventoryTest.kt)
tests+=(cz.banger.fit.data.JournalInventoryTestKt)
sources+=(InitialProfile.kt InitialProfileTest.kt)
tests+=(InitialProfileTestKt)
sources+=(DirectoryFixture.kt InitialDirectoryTest.kt)
tests+=(InitialDirectoryTestKt)
sources+=("$fixtures/PickerWindowTrace.kt" PickerWindowTraceTest.kt)
tests+=(cz.banger.fit.data.PickerWindowTraceTestKt)
kotlinc -version
java -version
timeout 120 kotlinc "${sources[@]}" -include-runtime -d "$tmp/tests.jar"
for test in "${tests[@]}"; do
    echo "RUN $test"
    timeout 15 java -cp "$tmp/tests.jar" "$test"
done
echo "PASS: all ${#tests[@]} host test programs"
